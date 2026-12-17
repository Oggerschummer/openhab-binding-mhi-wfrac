# Development

[← Binding](../README.md)

## How it fits together

```text
WF-RAC units ⇄ openHAB (one aircon thing per unit, found by mDNS)
```

The binding started as a Java port of [mqtt4mhi](https://github.com/Oggerschummer/mqtt4mhi)
(`mqtt4mhi/wfrac.py` and the account handling in `mqtt4mhi/bridge.py`). Its history up to
1.3.0 was moved here from the `openhab-binding-mhi-wfrac/` folder of that repository.

| Package | Content |
|---|---|
| `internal.protocol` | codec, client, account handling, simulator-testable `WfracDevice` (no openHAB dependency) |
| `internal` | handler factory (shared storage and virtual-thread executor), constants, configuration |
| `internal.handler` | `MhiWfracHandler` (one unit) |
| `internal.discovery` | `MhiWfracDiscoveryParticipant`: openHAB's mDNS discovery for `_beaver._tcp.local.`; the MAC from the host name is the thing ID, so a new IP address updates the existing thing |

- Commands arriving within 300 ms are combined into one `setAirconStat`.
- REFRESH commands for all channels are combined into one poll.
- HTTPS with an own trust-all SSL context for these connections only; falls back to HTTP.
- The blocking module I/O (polls, commands, removal) runs on virtual threads, not on openHAB's
  shared scheduler; the transport serialises requests with a `ReentrantLock` and spaces them by 1 s.
  A poll is skipped while the previous one is still running.
- Operator ID (V1): derived from the thing UID unless set; it, the account state and the firmware
  are kept in openHAB's storage (`mhi-wfrac`, keys `<thing UID>.<name>`) and removed with the thing.
- Debug data (module answer, decoded state block, account handling, last command) is logged at
  `TRACE`.
- The time zone sent on registration is openHAB's regional setting.

### Translations

`src/main/resources/OH-INF/i18n/`: `mhi-wfrac.properties` is the English base and must match
`thing-types.xml` and `addon.xml`; `mhi-wfrac_<language>.properties` holds one file per language
(UTF-8, same keys). Status texts use the keys `offline.*`, the inbox label `discovery.aircon.label`, with `{0}` for the value.
To correct a language, edit its file; to add one, copy the English file and translate the values,
never the keys. Channel IDs, option values and parameter names stay English. `I18nTest` checks
that every file has exactly the keys and placeholders of the English file, that the list of
languages matches, and that texts with `{0}` contain no single straight quote (MessageFormat
would drop the rest of the text).

### Protocol in short

- `POST https://<ip>:51443/beaver/command/<command>`, self-signed certificate.
- Body: `{"apiVer","command","deviceId","operatorId","timestamp"[,"contents"]}`.
- State: `airconStat`, base64; byte layout and value segments documented at the top of
  `AirconStatCodec.java`.
- Account types and selection: [Devices and firmware](devices-and-firmware.md#accounts-on-the-unit).

## Tests

`mvn verify` runs the unit tests against a Java simulator of the module (`FakeUnit`) and the
codec test vectors in `src/test/resources/vectors.json`. The vectors were generated from
mqtt4mhi's Python codec (`tools/gen_vectors.py` in that repository) and are kept here as a
fixed reference: the Java codec must reproduce them exactly.

GitHub Actions builds and tests the binding against openHAB 5.2.5 and 5.3.0.M7 and keeps the
5.2.5 jar as artifact `mhi-wfrac-binding`.

**Testing a running openHAB without units:** mqtt4mhi's `tools/fake_unit_server.py` serves
its simulated unit over HTTP (needs a checkout of mqtt4mhi). Several units: one process each on its own loopback address
(`--bind 127.0.0.2 --mac AABBCCFFFFFF`, …), and one thing per process added by hand with the MAC
as thing ID and the address as *Host* (the simulator does not announce itself).

## Building

Needs JDK 21 and Maven 3.9 or later (macOS: `brew install maven`; if Homebrew also installed a newer
JDK, point Maven at JDK 21 with `JAVA_HOME`).

```bash
mvn verify                             # build + tests -> target/org.openhab.binding.mhiwfrac-<version>.jar
mvn verify -Dohc.version=5.3.0.M7      # compile and test against another openHAB core version
mvn spotless:apply                     # reformat to the openHAB code style (the build checks it)
```

`pom.xml` inherits openHAB's official add-on parent POM (`org.openhab.addons.reactor.bundles`,
from openHAB's Maven repository). The build is therefore the same as for a bundle in
`openhab-addons`: Eclipse compiler with null analysis, bnd generates `MANIFEST.MF` and the
`OSGI-INF/` component descriptors from the `@Component` annotations, Spotless checks the code
style, the thing-type XML is validated against openHAB's schema, the Karaf feature is resolved
and the static code analysis (Checkstyle, PMD, SpotBugs) runs with the rules of
`openhab-addons`, adapted in `tools/static-code-analysis/`. Not run: the EPL license-header
check (the binding is MIT).

The parent's version is the openHAB release the binding is built against by default. Raise it in
`pom.xml` when a newer openHAB becomes the baseline.

## Releasing

1. Set the new version in `<version>` of `pom.xml`, add it to the CHANGELOG and update the
   download links in `README.md` (*Download*); merge into `main`.
2. Create a GitHub release with the tag `mhi-wfrac-<version>` (e.g. `mhi-wfrac-1.3.0`).
3. The workflow `release.yml` builds and tests the binding and attaches
   `org.openhab.binding.mhiwfrac-<version>.jar` to the release. It stops if the tag does not
   match that version.
4. Update the marketplace post (changelog and jar link).

Release downloads stay until the release is deleted. Releases 1.0.0 to 1.3.0 were first
published in mqtt4mhi and moved here with the same jars.
Every push also builds the jar as a CI artifact `mhi-wfrac-binding` (logged-in users only,
kept 90 days).

Versioning: `MAJOR.MINOR.PATCH`.
