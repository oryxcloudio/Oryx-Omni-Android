// Oryx Omni's one addition inside radiance, for running Lantern inside one of Oryx Omni's relays. The
// build (scripts/fetch-core.mjs in the Windows app, .github/get-lantern.sh in the Android app)
// copies this file into radiance's vpn package and adds two calls to it:
//
//   - oryxUpstream(&opts) at the end of buildOptions, after jsonRoundTrip, and
//   - list = oryxUpstreamList(list) at the start of the tunnel's loadOutboundsLocked and
//     updateNonSelectableOutboundsLocked, so servers added later (a fresh config) dial the same way.
//
// With ORYX_UPSTREAM_SOCKS set to host:port (oryx-lantern's --through), every Lantern server
// that dials directly is given the detour "oryx-upstream", a SOCKS5 outbound to that address.
// Without it, both calls return at once and nothing changes.
//
// Test 0.9.13 set the detour on the options radiance's server manager still held (they share
// pointers with buildOptions' input), so the manager saved its servers pointing at
// oryx-upstream and Lantern broke even without a relay. Here the detour is only ever set on
// copies: buildOptions' output is fresh from jsonRoundTrip, and oryxUpstreamList copies each
// server before touching it. oryx-lantern also gives a relayed run its own data folder.

package vpn

import (
	"context"
	"log/slog"
	"net"
	"os"
	"strconv"

	box "github.com/getlantern/lantern-box"
	C "github.com/sagernet/sing-box/constant"
	O "github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing/common/json"

	"github.com/getlantern/radiance/servers"
)

const oryxUpstreamTag = "oryx-upstream"

func oryxUpstreamAddr() (string, uint16, bool) {
	addr := os.Getenv("ORYX_UPSTREAM_SOCKS")
	if addr == "" {
		return "", 0, false
	}
	host, portText, err := net.SplitHostPort(addr)
	port, _ := strconv.Atoi(portText)
	if err != nil || host == "" || port <= 0 || port > 65535 {
		slog.Error("oryx: bad ORYX_UPSTREAM_SOCKS, ignored", "value", addr)
		return "", 0, false
	}
	return host, uint16(port), true
}

// oryxSkips are the outbound types that dial nothing themselves.
func oryxSkips(kind string) bool {
	switch kind {
	case C.TypeDirect, C.TypeBlock, C.TypeDNS, C.TypeSelector, C.TypeURLTest:
		return true
	}
	return false
}

// oryxDetour points options that dial directly at oryx-upstream. It reports whether the
// options could dial at all; ones that already dial through another outbound are left alone,
// since that one in turn comes here.
func oryxDetour(o any) bool {
	w, ok := o.(O.DialerOptionsWrapper)
	if !ok {
		return false
	}
	d := w.TakeDialerOptions()
	if d.Detour == "" {
		d.Detour = oryxUpstreamTag
		w.ReplaceDialerOptions(d)
	}
	return true
}

// oryxUpstream changes the options buildOptions returns. They must be fresh from jsonRoundTrip,
// never the options the server manager keeps.
func oryxUpstream(opts *O.Options) {
	host, port, ok := oryxUpstreamAddr()
	if !ok {
		return
	}
	routed, left := 0, 0
	for i := range opts.Outbounds {
		if opts.Outbounds[i].Tag == oryxUpstreamTag || oryxSkips(opts.Outbounds[i].Type) {
			continue
		}
		if oryxDetour(opts.Outbounds[i].Options) {
			routed++
		} else {
			left++
		}
	}
	for i := range opts.Endpoints {
		if oryxDetour(opts.Endpoints[i].Options) {
			routed++
		} else {
			left++
		}
	}
	opts.Outbounds = append(opts.Outbounds, O.Outbound{
		Type: C.TypeSOCKS,
		Tag:  oryxUpstreamTag,
		Options: &O.SOCKSOutboundOptions{
			ServerOptions: O.ServerOptions{Server: host, ServerPort: port},
			Version:       "5",
		},
	})
	slog.Info("oryx: Lantern's servers dial through Oryx Omni's relay", "upstream", net.JoinHostPort(host, strconv.Itoa(int(port))), "servers", routed, "left_direct", left)
}

// oryxUpstreamList returns a copy of list whose servers dial through oryx-upstream. The
// servers in list itself, which the server manager keeps and saves, are never changed. A server
// that can't be copied is left out rather than let dial directly.
func oryxUpstreamList(list servers.ServerList) servers.ServerList {
	if _, _, ok := oryxUpstreamAddr(); !ok {
		return list
	}
	ctx := box.Context(context.Background())
	out := list
	out.Servers = make([]*servers.Server, 0, len(list.Servers))
	for _, s := range list.Servers {
		if s == nil {
			continue
		}
		c := *s
		switch o := s.Options.(type) {
		case O.Outbound:
			cp, err := oryxCopy(ctx, o)
			if err != nil {
				slog.Warn("oryx: left out a server that could not be copied", "tag", s.Tag, "error", err)
				continue
			}
			if !oryxSkips(cp.Type) {
				oryxDetour(cp.Options)
			}
			c.Options = cp
		case O.Endpoint:
			cp, err := oryxCopy(ctx, o)
			if err != nil {
				slog.Warn("oryx: left out a server that could not be copied", "tag", s.Tag, "error", err)
				continue
			}
			oryxDetour(cp.Options)
			c.Options = cp
		}
		if len(s.Detours) > 0 {
			c.Detours = make([]O.Outbound, 0, len(s.Detours))
			copied := true
			for _, d := range s.Detours {
				cp, err := oryxCopy(ctx, d)
				if err != nil {
					copied = false
					break
				}
				if !oryxSkips(cp.Type) {
					oryxDetour(cp.Options)
				}
				c.Detours = append(c.Detours, cp)
			}
			if !copied {
				slog.Warn("oryx: left out a server whose detours could not be copied", "tag", s.Tag)
				continue
			}
		}
		out.Servers = append(out.Servers, &c)
	}
	return out
}

// oryxCopy makes a deep copy through sing-box's JSON, as jsonRoundTrip does.
func oryxCopy[T any](ctx context.Context, v T) (T, error) {
	buf, err := json.MarshalContext(ctx, &v)
	if err != nil {
		var zero T
		return zero, err
	}
	return json.UnmarshalExtendedContext[T](ctx, buf)
}
