<img src="doc/logo.svg" alt="MHI WF-RAC binding logo" width="96" align="right">

# mhi-wfrac – openHAB binding

Controls Mitsubishi Heavy Industries air conditioners with the WF-RAC Wi-Fi module
(Smart M-Air app) directly from openHAB – no cloud, no MQTT, no extra container.

| | |
|---|---|
| openHAB | 5.2.x and 5.3 |
| Binding ID | `mhi-wfrac` |
| Version | see [`pom.xml`](pom.xml) · [CHANGELOG](CHANGELOG.md) |
| Tested with | 3 × SRK20ZS-WF and 1 × SRK25ZS-WF on 2 × SCM40ZS-W ([details](docs/devices-and-firmware.md#tested-units)) |

## Download

**[⬇ Download the binding jar 2.1.0](https://github.com/Oggerschummer/openhab-binding-mhi-wfrac/releases/download/mhi-wfrac-2.1.0/org.openhab.binding.mhiwfrac-2.1.0.jar)**
– [release notes](https://github.com/Oggerschummer/openhab-binding-mhi-wfrac/releases/tag/mhi-wfrac-2.1.0) · [all releases](https://github.com/Oggerschummer/openhab-binding-mhi-wfrac/releases). No GitHub account needed.

Development builds (before a release, GitHub login needed): newest successful run under
[Actions → build](https://github.com/Oggerschummer/openhab-binding-mhi-wfrac/actions/workflows/build.yml),
artifact `mhi-wfrac-binding` (a zip with the jar).

**Coming from 1.x?** 2.0.0 has breaking changes (no bridge, new thing UIDs, no network scan,
no *Energy Total*): read [Updating from 1.x](#updating-from-1x) before replacing the jar.

## Install

1. Get the jar (see [Download](#download)) or build it yourself
   ([Development](docs/development.md#building)).
2. Copy it into openHAB's `addons` folder (Docker: the volume at `/openhab/addons`).
   openHAB loads it by itself.
3. To update, replace the jar. Keep only one version in `addons`. From 2.0.x nothing else is
   needed: existing things get the new channels of a later version automatically.

## First setup

1. The units announce themselves in the network (mDNS). A few seconds after installing they
   appear in *Things → Inbox* as `WF-RAC Air Conditioner (<MAC address>)`. Add them.
2. Each unit registers itself and goes ONLINE. Link items to the channels.

There is one thing per indoor unit; its ID is the MAC address of the module.

Units not found? mDNS only reaches units in openHAB's own network. Units in another network
are not discovered: add them by hand (see [Text configuration](#text-configuration-things), or
*Things → + → MHI WF-RAC Binding* in the UI) with the MAC address as thing ID and the IP address
as *Host*. More: [Troubleshooting](docs/troubleshooting.md).

## Everyday use

- **Searching again:** *Things → + → MHI WF-RAC Binding* or *Inbox → Scan* asks the network
  once; new units also show up by themselves.
- **New IP address:** the unit announces its new address and openHAB updates the thing's *Host*.
- **Using the Smart M-Air app at the same time:** fine, see [Devices and firmware](docs/devices-and-firmware.md).
- **Several commands at once** (e.g. a rule setting mode and temperature) are sent to the
  unit together.

## Settings

| Setting | Default | What it does |
|---|---|---|
| Host (`host`) | – | IP address of the unit; filled in by discovery |
| Port (`port`) | 51443 | (advanced) |
| Refresh Interval (`refreshInterval`) | 30 s | How often the unit is updated (min. 10 s) |
| Timeout (`timeout`) | 10 s | How long to wait for the unit's answer (2–60 s). After 3 missed updates the unit is offline. (advanced) |
| Operator ID (`operatorId`) | automatic | Name the binding registers under on older firmware (advanced). Leave empty. |

The binding keeps each unit's registration data (operator ID, account management, firmware) in
openHAB's storage, not in the thing. It is removed when the thing is deleted.

## Channels

| Channel | Type | Values |
|---|---|---|
| Power `power` | Switch | |
| HVAC Mode `hvac-mode` | String | `off`, `auto`, `cool`, `heat`, `dry`, `fan_only` – also switches on/off |
| Operating Mode `mode` (advanced) | String | `auto`, `cool`, `heat`, `dry`, `fan_only` – mode only, power unchanged; use with *Power* instead of *HVAC Mode* |
| Setpoint `target-temperature` | Number:Temperature | 18–30 °C, 0.5 steps |
| Fan `fan` | String | `auto`, `quiet`, `low`, `medium`, `high` |
| Vane Up/Down `vane-vertical` | String | `auto`, `high`, `up_mid`, `middle`, `down_mid` |
| Vane Left/Right `vane-horizontal` | String | `auto`, `left`, `left_mid`, `center`, `right_mid`, `right`, `wide`, `spot` |
| 3D Auto `auto-3d` | Switch | |
| Unit Temp `indoor-temperature` | Number:Temperature | sensor in the unit's housing (read only) |
| Outdoor Temp `outdoor-temperature` | Number:Temperature | read only |
| Energy Run `energy-run` | Number:Energy | since the unit was last switched on (advanced, read only) |
| Error `error-code` | String | `00` = OK, otherwise `E…` / `M…` (read only) |
| Compressor Demand `compressor-demand` | Switch | `ON` while this unit calls for the compressor, `OFF` while it is on but idle (read only) |
| Defrost `defrost` | Switch | `ON` while the outdoor unit defrosts its coil; heating pauses meanwhile (read only) |

On a multi-split every running indoor unit reports the energy of the whole outdoor unit.
*Compressor Demand* is reported per indoor unit: the shared compressor may still run for another unit while it is `OFF`.

For troubleshooting, set the logger `org.openhab.binding.mhiwfrac` to `TRACE`: every update is
then logged with the module's answer, the decoded state and the last command
(see [Troubleshooting](docs/troubleshooting.md)).

## Text configuration (`.things`)

```
Thing mhi-wfrac:aircon:348e89xxxxxx "Klima Wohnen" [ host="192.168.xxx.xxx" ]
```

Use the module's MAC address (12 hex digits, lower case, no colons) as thing ID: then a new IP
address announced by the module updates the thing, as for things added from the inbox.

## Full example

The folder [`docs/examples`](docs/examples) holds a complete setup for one indoor unit:

| File | Content |
|---|---|
| [`mhi-wfrac.things`](docs/examples/mhi-wfrac.things) | the thing (skip it if you add things from the inbox) |
| [`mhi-wfrac.items`](docs/examples/mhi-wfrac.items) | an equipment group with all channels, semantic tags included |
| [`mhi-wfrac-ac-tile.yaml`](docs/examples/mhi-wfrac-ac-tile.yaml) | a tile widget for the Main UI |

![AC tile, light theme](docs/examples/ac-tile-light.png)
![AC tile, dark theme](docs/examples/ac-tile-dark.png)

The tile shows the setpoint and the room temperature, a power switch, a setpoint slider, the five
modes and buttons for fan speed and vanes. While the unit is off, the controls are dimmed and the
selected mode stays marked, so you see what the unit will do when switched on. Small icons appear
only when active: the compressor is running (flame when heating, snowflake otherwise) or the
outdoor unit is defrosting.

To use it:

1. Copy the two text files to `conf/things` and `conf/items` and replace the MAC address and IP
   address, or create the same items in the UI.
2. In the Main UI open **Developer Tools → Widgets**, create a widget, replace its YAML with the
   content of `mhi-wfrac-ac-tile.yaml` and save.
3. Add the widget to a page and select the items. In a page's YAML a column looks like this:

```yaml
- component: oh-grid-col
  config:
    width: "100"
    medium: "50"
  slots:
    default:
      - component: widget:mhi_wfrac_ac_tile
        config:
          title: Bedroom
          power_item: Bedroom_AC_Power
          mode_item: Bedroom_AC_Mode
          setpoint_item: Bedroom_AC_Setpoint
          temp_item: Bedroom_AC_Temperature
          fan_item: Bedroom_AC_Fan
          vane_v_item: Bedroom_AC_Vane_Vertical
          vane_h_item: Bedroom_AC_Vane_Horizontal
          demand_item: Bedroom_AC_Compressor
          defrost_item: Bedroom_AC_Defrost
```

Notes:

- The widget is an example to start from: texts, colours and layout are meant to be adapted.
- Link the mode item to the `mode` channel (not `hvac-mode`): the tile shows the selected mode also
  while the unit is off; power is switched with the power item.
- The slider covers 18–30 °C in 0.5 °C steps. On a system that shows temperatures in °F, change
  `min`, `max` and `step` of the `oh-slider` in the YAML (for example 64, 86 and 1); see also
  [Known limitations](#known-limitations).
- The icons come from [Iconify](https://iconify.design) and need internet access in the browser.

## Updating from 1.x

### Breaking changes compared to 1.3.0

- **No bridge any more.** The WF-RAC bridge (`mhi-wfrac:bridge`) is gone; air conditioners are
  standalone things. Things of 1.x are not taken over: they have to be deleted and added again.
- **New thing UIDs:** `mhi-wfrac:aircon:<bridge>:<mac>` becomes `mhi-wfrac:aircon:<mac>`, so the
  channel UIDs change too. Items have to be linked again; the channel IDs themselves stay.
- **No network scan.** Units are found only by their mDNS announcements, so only in openHAB's own
  network. Units elsewhere, or whose announcements have stopped, are added by hand (MAC address as
  thing ID, IP address as *Host*). The bridge settings `useMdns`, `followIpChanges`, `scanSubnets`,
  `backgroundScan`, `scanPort` and `connectTimeout` are gone.
- **Channel *Energy Total* (`energy-total`) removed.** Its counter is not carried over.
- **Channel *Raw Data* (`raw`) removed** (its content is logged at `TRACE` instead).
- **Refresh Interval and Timeout per thing only:** there are no bridge values to inherit; empty
  means the defaults 30 s and 10 s.
- **Thing properties:** `accountMode`, `operatorId`, the energy counter and the other registration
  data are no longer thing properties (they are kept in openHAB's storage). Only vendor, model,
  firmware and MAC address are shown.
- **`.things` files:** the `Bridge … { Thing aircon … }` syntax no longer works; use one
  `Thing mhi-wfrac:aircon:<mac> … [ host="…" ]` line per unit.
- **Logging:** messages that were logged at `INFO` or `WARN` (registration, firmware changes,
  refused commands) are now at `DEBUG`.
- **Inbox:** units are listed as `WF-RAC Air Conditioner (<MAC address>)` instead of `WF-RAC <ip>`.

### How to update

1. **With 1.x still installed**, delete the air conditioner things, then the bridge. Each unit then
   removes the binding's registration (on firmware with account management V1).
2. Replace the jar with the current version.
3. Add the units from the inbox (`WF-RAC Air Conditioner (<MAC address>)`).
4. Link your items to the new things. The channel IDs are the same; only the thing part of the
   channel UID changes, from `mhi-wfrac:aircon:<bridge>:<mac>` to `mhi-wfrac:aircon:<mac>`.
   *Energy Total* (`energy-total`) is gone; items linked to it are no longer updated.
   The old links stay as orphans; the console command `openhab:links orphan purge` removes them.

`.things` files: replace the `Bridge … { Thing aircon … }` block by one `Thing` line per unit (see
[Text configuration](#text-configuration-things)).

## Moving from mqtt4mhi

1. Install the binding and add **one** unit. mqtt4mhi can keep running.
2. Link a few items to the new thing and test.
3. Add the other units, move the items over and stop mqtt4mhi.

## Languages

Labels, descriptions, options, status texts and inbox labels are translated into Bulgarian,
Catalan, Chinese, Czech, Danish, Dutch, Finnish, French, German, Greek, Hebrew, Hungarian,
Italian, Latvian, Lithuanian, Luxembourgish, Norwegian, Persian, Polish, Portuguese (also
Brazilian), Slovak, Slovenian, Spanish, Swedish, Turkish and Ukrainian. English and German are
reviewed by a native speaker, the other languages are not yet: corrections are welcome. Channel
IDs, option values and parameter names stay English.

openHAB copies the channel names and descriptions into a thing when it is added, in the language
set at that moment. After changing openHAB's language, existing things keep their channel texts;
options, settings and status texts follow the new language at once. To get the new channel texts,
delete the thing and add it again from the inbox: item links stay.

## Known limitations

- Not every module firmware has been tested with Java's encryption; if the secure
  connection fails, the binding falls back to an unencrypted one.
- The mDNS announcements of a module can stop after a while, as the module's firmware goes
  stale. This is not caused by the binding; it appears to be a bug in the module firmware.
  The unit is then not discovered any more, and its *Host* is not updated after an IP address
  change. Control is not affected: channels keep working, and changes made with the app or
  the remote control still show up. A short power cut of the indoor unit restarts the module
  and brings its announcements back. Alternatively, add the thing by hand with the MAC address
  as thing ID and the IP address as *Host*; a fixed IP address for each module (DHCP
  reservation) avoids the address problem.
- The module works in °C only (setpoint in 0.5 °C steps from 18 to 30 °C). openHAB converts
  values and commands to and from °F, and on a system that shows temperatures in °F the binding
  gives the setpoint limits as 64–86 °F in steps of 1. Only an item whose own unit differs from
  the system's (for example a °C item on a °F system) needs its state description adjusted by
  hand. Commands are always rounded to the nearest 0.5 °C and limited to 18–30 °C.

## Acknowledgements

This binding would not have been possible without the community projects that decoded the
WF-RAC protocol and the behaviour of the modules. Many thanks to the contributors of the
[Home Assistant community thread](https://community.home-assistant.io/t/mitsubishi-wifi-module-wf-rac-smart-m-air/411025),
the [ioBroker protocol notes](https://forum.iobroker.net/assets/uploads/files/1671273723273-mitsubishi-wf-rac.txt),
[jeatheak/Mitsubishi-WF-RAC-Integration](https://github.com/jeatheak/Mitsubishi-WF-RAC-Integration),
[KRomstedt/wfrac](https://github.com/KRomstedt/wfrac),
[d4rkd0s/WF-RAC](https://github.com/d4rkd0s/WF-RAC) and
[blues-sechseck/Mitsubishi-WF-RAC-Integration](https://github.com/blues-sechseck/Mitsubishi-WF-RAC-Integration) /
[pywfrac](https://github.com/blues-sechseck/pywfrac) (new account management).
The binding is a Java port of [mqtt4mhi](https://github.com/Oggerschummer/mqtt4mhi), which builds on their work; details in
[REFERENCES.md](REFERENCES.md).

## Trademark disclaimer

Mitsubishi Heavy Industries, MHI, WF-RAC, Smart M-Air and all other product and company names
mentioned here are trademarks™ or registered® trademarks of their respective holders. They are
used for reference only, to name the devices this binding works with. This binding is an
independent community project. It is not affiliated with, endorsed, sponsored or supported by
Mitsubishi Heavy Industries, Ltd., Mitsubishi Heavy Industries Thermal Systems, Ltd. or any of
their affiliates. No rights to their trademarks are claimed.
