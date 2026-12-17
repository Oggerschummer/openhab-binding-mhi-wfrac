# Devices and firmware

[← Binding](../README.md)

## Tested units

| Indoor units | Outdoor units | Module firmware | Account type |
|---|---|---|---|
| 3 × SRK20ZS-WF, 1 × SRK25ZS-WF | 2 × SCM40ZS-W (multi-split) | `WF-RAC-HTTPS` 033/222 | V2 |

These units report the thing property *Model ID* `1`. Other units with a WF-RAC module are
expected to work as well, but have not been tested. Reports of other models are welcome.

## Accounts on the unit

Before something may control a unit, it has to register with the Wi-Fi module ("account").
How that works depends on the module's firmware. The binding detects it per unit and
handles it automatically – there is nothing to set.

| Account type | Firmware (examples) | What it means for you |
|---|---|---|
| **V1** (older) | before November 2026 | Each client (app, binding, other integrations) has its own account. |
| **V2** (new) | `WF-RAC` 010/142, `WF-RAC-HTTPS` 033/222, `WCBN4612L` 054/999 | All clients share one account: the unit's own. |
| **aws** | `WF-RAC-HTTPS` 025/200 | The unit accepts no accounts, but takes commands without one. |

The binding logs the type per unit at `DEBUG` ("Registered … with account management v2"), and with
`TRACE` in every update (`account_mode`); see [Logging](troubleshooting.md#logging).

## Firmware updates

- Updates are installed through the **Smart M-Air app** and **can't be undone**.
- After an update the unit may switch to account type V2. The binding notices this on the
  next status update and registers again by itself.

## Using the Smart M-Air app at the same time

That's fine. The app and the binding can both control the same unit; every change shows up
everywhere with the next status update.

Removing a unit from the binding never logs out the app: with V2 and `aws` no account is
deleted at all, and with V1 only the binding's own account is deleted, never one it took over
from the app.

## When a unit gets a new IP address

The unit announces its new address (mDNS) and openHAB updates the thing's *Host*. This needs
the MAC address as thing ID, as for things added from the inbox. If the module's announcements
have stopped, see [Known limitations](../README.md#known-limitations).

Tip: give the units fixed addresses in your router; then nothing needs to follow.

## Security

- The modules use a self-signed certificate, so certificate checks are switched off for
  them.
- Modules that do not answer over HTTPS are tried with plain HTTP; that traffic is not
  encrypted.
- The accounts are no protection: **anyone in your network can control the units.** Keep
  them in a network you trust.

<details>
<summary>Technical background</summary>

- **Choice of account type** (same rule as the official app), from the firmware versions the
  unit reports: ZT series (model 3) → V2 from wireless version 40; other models → V2 for MCU
  version 140–199 or 220–299; otherwise V1.
- **V2 writes** use `apiVer` `"2.0"`, the unit's MAC as operator ID and `"opemode": 0`.
  Reads stay on `apiVer` `"1.0"`.
- **Fallbacks:** if a registration is refused with result 10/20 or a command with 2/20, the
  other type is tried once and kept if it works. A unit that refuses every registration is
  used in `aws` mode; after a firmware change it follows the rule above again.
- Details and sources: [Development](development.md), [REFERENCES.md](../REFERENCES.md).

</details>

Next: [Troubleshooting](troubleshooting.md)
