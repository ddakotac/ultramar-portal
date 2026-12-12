# Outremer Android device gateway

**Status:** Future architecture plan. This document records the intended boundary; it does not describe a deployed gateway or current Portal feature.

## Decision

The centralized ADB gateway will run on **OHS**, as a standalone host-level Linux service. It will not run on Cassia, Esther or another workstation, and it will not be embedded in this Android application.

The initial gateway project has no Home Assistant dependency and no HA integration requirement. HA may become an optional consumer later, after the standalone service is accepted.

## Separation of responsibilities

### OHS gateway

The gateway owns Android maintenance transport and provisioning:

- One centrally managed ADB server and host authorization identity.
- USB, paired Wireless Debugging and supported network ADB transports.
- Device discovery, connection health, reconnect and transport-to-device identity mapping.
- Device profiles, named targets and fleet membership, reusing the existing Outremer Android Provisioner MkI/MkIa work.
- APK retrieval from the Gitea catalog, SHA-256 verification, send and install.
- Controlled provisioning and maintenance actions with per-device results.

Ultramar Terminal is the primary operator-facing client. Workstations submit authenticated requests to OHS; they do not each pair with or maintain independent connections to every Android device.

### Portal Android application

Portal remains the Android launcher and on-device runtime. It is not the gateway and does not host ADB. Existing local provisioning, HA and MQTT functions remain separate.

Portal may later expose selected runtime state/capabilities or consume gateway-managed provisioning, but neither is a prerequisite for the gateway.

### Home Assistant / Focus

HA is not in the initial control path. The gateway must continue operating when HA is unavailable. An HA integration or automation-facing action surface is a possible later adapter, not a foundational dependency.

## Transport and security boundaries

- OHS runs the ADB server locally; its server port (normally TCP 5037) remains loopback-only and is never exposed as a LAN/WAN API.
- UT clients use authenticated SSH or a narrow authenticated gateway API with an explicit command allowlist.
- ADB authorization keys belong to the gateway service identity. Do not copy a workstation's private ADB keys to OHS.
- A physical device may have several transports (USB serial, hostname, IP:port); these must resolve to one logical device identity.
- Prefer paired Wireless Debugging when supported. Use USB for enrollment/recovery. Retain legacy TCP/5555 only where firmware requires it, restricted to the trusted LAN and never internet-forwarded.
- Do not root a device solely to keep ADB available.
- Distinguish network reachability, ADB connection state, ADB authorization and device identity. Never report a stale or unauthorized transport as an online managed device.
- Fleet operations must return per-device outcomes and expose partial completion.

## Relationship to this repository

This project remains an Android application. The Linux gateway and UT remote client are separate components in the Outremer device-management ecosystem. The canonical gateway architecture and command proposal are maintained in [Ultramar Terminal](https://git.outremer.quest/dildak/ultramar-terminal/src/branch/main/repo/android-gateway-plan.md).

## Deferred work

- Home Assistant integration and automation-facing services.
- Portal UI for fleet management.
- Runtime app launch/foreground reporting through the gateway.
- Scheduled health checks, automatic reconnection policies beyond transport maintenance, and fleet-wide deployment orchestration.
- Any replacement of the existing Portal, Panel Assistant, Companion or MQTT runtime paths.
