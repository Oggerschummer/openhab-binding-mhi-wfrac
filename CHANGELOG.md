# Changelog – mhi-wfrac openHAB binding

Versioning: `MAJOR.MINOR.PATCH`.

## 2.1.0 – 2026-12-23

New channels, read from the normal status poll (no extra request to the unit). Runs on openHAB 5.2,
like 2.0.x; existing things get the new channels automatically after the update.

- **Compressor Demand** (`compressor-demand`): `ON` while the indoor unit calls for the compressor,
  `OFF` while it is on but idle because the setpoint is reached. Reported per indoor unit, also on a
  multi-split.
- **Defrost** (`defrost`): `ON` while the outdoor unit defrosts its coil; heating pauses meanwhile.

Improvements:

- **°F systems:** the setpoint limits are given as 64–86 °F in steps of 1 instead of 18–30 °C, so
  UI sliders on the setpoint item cover the unit's range.
- **Full example** in `docs/examples`: things, items and a tile widget for the Main UI.

## 2.0.1 – 2026-12-17

Fixes, from the review of the version proposed for the official openHAB add-ons. Runs on openHAB 5.2,
like 2.0.0; nothing to change after the update.

- **Removing a thing never logs out the app:** on modules with account management V1, an account the
  binding took over from the unit's account list (e.g. the app's) is no longer deleted on removal.
- **Removal:** polling stops as soon as a thing is removed, nothing is written for it afterwards, and
  the removal completes even while the binding is being stopped. A unit that was still registering
  when its thing was removed is deregistered as well.
- **HTTPS/HTTP:** after a failed request both protocols are tried again, e.g. when a firmware update
  of the module changed the protocol.
- **Stopping the binding:** an interrupted request is not retried over HTTP, and no command is sent
  from the cached state while the binding stops.
- **Logging:** every command is logged at `DEBUG` with the value actually sent (e.g. a setpoint
  clamped to 18–30 °C).
- Docs: plain-HTTP note in *Security*, V1 account note under *Using the Smart M-Air app*.
- Tests rewritten as plain JUnit 5 tests.

## 2.0.0 – 2026-12-15

### Breaking changes compared to 1.3.0

Before updating, delete the things of 1.x with 1.x still installed, then add the units again from
the inbox and relink the items; see *Updating from 1.x* in the README.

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

### Added
- Discovery through openHAB's own mDNS discovery: units appear in the inbox as
  `WF-RAC Air Conditioner (<MAC address>)` without a bridge. The MAC address is the thing ID
  (`mhi-wfrac:aircon:<mac>`), so a unit that comes back with a new IP address updates the
  *Host* of its thing.
- Status text "Module not reachable: …" when a unit misses 3 updates (translated).
- Trademark disclaimer in the README.
- Known limitation in the README: modules whose mDNS announcements stop, and how to fix it.

### Changed
- Module I/O runs on virtual threads instead of openHAB's shared thread pool; a poll is skipped
  while the previous one still runs.
- Registration data (operator ID, account management, firmware) is kept in openHAB's storage
  instead of the thing properties, and removed with the thing. Things from `.things` files keep
  it across restarts.
- *Refresh Interval* and *Timeout* are set per thing (defaults 30 s and 10 s).
- Log messages are at `DEBUG` (and `TRACE`); the binding no longer logs at `INFO` or `WARN`.
- Shorter add-on description; status texts start with a capital letter.
- The binding moved from the `openhab-binding-mhi-wfrac/` folder of
  [mqtt4mhi](https://github.com/Oggerschummer/mqtt4mhi) to its own repository, with its history.
  Releases 1.0.0 to 1.3.0 are available here, with the same jars.
- CI builds and tests against openHAB 5.2.5 and 5.3.0.M7 (was 5.3.0.M6).

### Removed
- WF-RAC bridge (`mhi-wfrac:bridge`), the network scan and the bridge's own mDNS listener.
  Units in another network are added by hand (MAC address as thing ID, IP address as *Host*).
- Channel *Energy Total* (`energy-total`). Items linked to it get no more updates.
- Channel *Raw Data* (`raw`). Its content (module answer, decoded state block, account handling,
  last command) is now logged at level `TRACE` instead: `log:set TRACE org.openhab.binding.mhiwfrac`.
  Items linked to this channel get no more updates; remove their links.

## 1.3.0 – 2026-12-12

### Added
- Translations into 27 languages (Portuguese also as Brazilian Portuguese): labels, descriptions and
  options of things, channels and settings, and the OFFLINE status texts. English and German are
  reviewed by a native speaker, the others are not yet.
- The bridge shows how many of its air conditioners wait in the inbox next to ONLINE
  ("New in inbox: 2"); with none waiting it shows no text. Ignored entries do not count.
- Tests: every language file has the keys and placeholders of the English file; inbox count.

## 1.2.0 – 2026-12-10

### Added
- English translation file (`OH-INF/i18n/mhi-wfrac.properties`) as the base for translations;
  the OFFLINE status texts are translatable too.

### Changed
- The bridge no longer shows a status text next to ONLINE (it was the number of air
  conditioners, in German only).
- Channel `raw`: `last_command` is now a JSON object (changes, result, blob) instead of a string
  holding JSON.
- A command sent while a unit is offline or still starting is now logged as a warning instead of
  being dropped silently.
- Code quality: null annotations on all classes, openHAB's static code analysis (Checkstyle, PMD,
  SpotBugs) runs in the build, more tests for commands and translations.

### Fixed
- Option values in commands (`fan`, `mode`, vanes …) were converted with the system language, so
  on a system set to Turkish, values in capitals with an "I" (e.g. `HIGH`, `MIDDLE`) were rejected.
- A scan that was still queued when the bridge was disabled, removed or changed could register the
  mDNS listener again; the listener and its thread then stayed until openHAB restarted.
- If the bridge went ONLINE while an air conditioner was initialising, the unit could be polled by
  two jobs, one of which was never stopped. Polling also no longer starts again after a thing is
  disposed.

## 1.1.0 – 2026-12-10

### Added
- Discovery by mDNS announcements (`_beaver._tcp.local.`), the new default: units and new
  IP addresses are picked up as soon as they announce themselves; a manual scan sends one
  mDNS query. Bridge setting *Use mDNS Announcements for Discovery* (`useMdns`, default on).

### Changed
- With mDNS on, no network scan runs. The network scan settings (`scanSubnets`,
  `backgroundScan`, `scanPort`, `connectTimeout`) apply and are shown only with `useMdns` off.
- Existing bridges switch to mDNS on update; switch it off to keep scanning.
- Channel `mode` is now labelled *Operating Mode*, has a description and is an advanced channel
  (shown with *Show advanced*), as *HVAC Mode* covers power and mode in one channel. Links are kept.

### Fixed
- A network scan that was cancelled (settings changed, bridge switched to mDNS) never
  finished: no further scan could start and one of openHAB's discovery threads stayed blocked.

## 1.0.1 – 2026-12-10

### Changed
- Maven build on openHAB's add-on parent POM, replaces `build.sh`; version in `pom.xml`.
- OSGi components via `@Component`; manifest and descriptors generated by bnd.
- Code formatted to the openHAB code style.
- Tests run under JUnit 5.
- CI builds and tests against openHAB 5.2.5 and 5.3.0.M6.

## 1.0.0 – 2026-12-06

First version. Protocol and account management ported from mqtt4mhi 2.1.2.

### Added
- Bridge `mhi-wfrac:bridge`, offered in the inbox while none exists (random 10-digit hex
  ID, created once and stored): network scan settings (subnets, preset
  `auto, 192.168.0.0/24, 192.168.1.0/24`; port; connect timeout; background interval),
  IP-change following, and defaults for poll interval and timeout of its air conditioners.
  It scans by itself after start and after each settings change.
- Thing `mhi-wfrac:aircon` (bound to the bridge) with channels for power, HVAC mode, mode, setpoint, fan,
  vanes, 3D auto, temperatures, energy (run / total), error code and a raw debug channel.
- Account management V1 / V2 / aws, firmware rule, fallbacks, no account deletion under V2/aws.
- Legacy-bus handling for byte 12, lifetime energy counter.
- Network scan discovery per bridge (port 51443, `getDeviceInfo` with `airconId`).
- Commands within 300 ms are combined into one write.
- README in plain language: setup, everyday use (incl. switching off the periodic search),
  settings, channels; acknowledgements of the community projects that decoded the protocol.
- Build without Maven (`build.sh`). Releases tagged `mhi-wfrac-<version>` get the jar
  attached automatically. Tests: simulator ports and differential codec vectors
  from the Python implementation.
