# References & Acknowledgements

The binding `mhi-wfrac` would not have been possible without the community projects that
decoded the WF-RAC protocol and the behaviour of the modules. This page lists every source
and what was taken from it.

The binding started as a Java port of [mqtt4mhi](https://github.com/Oggerschummer/mqtt4mhi)
(`mqtt4mhi/wfrac.py` and the account handling in `mqtt4mhi/bridge.py`) and uses the WF-RAC
sources below through it.

---

## WF-RAC Protocol

| # | Source | Role in this project |
|---|--------|----------------------|
| 1 | [HA Community – Mitsubishi WF-RAC Smart M-Air](https://community.home-assistant.io/t/mitsubishi-wifi-module-wf-rac-smart-m-air/411025) | Primary protocol reverse-engineering thread. HTTP API endpoints, JSON body format, `airconStat` byte layout, CRC16-CCITT calculation, and `updateAccountInfo` / `deleteAccountInfo` operator-ID registration flow. |
| 2 | [ioBroker Forum – WF-RAC protocol notes](https://forum.iobroker.net/assets/uploads/files/1671273723273-mitsubishi-wf-rac.txt) | Byte-level documentation of `airconStat` and `airconStatCmd`/`airconStatRecv` blobs, temperature lookup tables, mode/fan/vane encodings. |
| 3 | [jeatheak/Mitsubishi-WF-RAC-Integration](https://github.com/jeatheak/Mitsubishi-WF-RAC-Integration) (now [blues-sechseck/Mitsubishi-WF-RAC-Integration](https://github.com/blues-sechseck/Mitsubishi-WF-RAC-Integration)) — *MIT licence* | Home Assistant custom component. `rac_parser.py` is the canonical encoding reference for `airconStatCmd`/`airconStatRecv` byte construction. The temperature lookup tables, the CRC16-CCITT routine and the `airconStat` encoding and decoding in `AirconStatCodec.java` are derived from it; its copyright notice is in [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md). |
| 4 | [KRomstedt/wfrac](https://github.com/KRomstedt/wfrac) | HA custom component. Referenced for `setAirconStat` contents field naming (`airconId`, `airconStatCmd`, `airconStatRecv`) and HTTPS-on-51443 transport confirmation. |
| 5 | [d4rkd0s/WF-RAC](https://github.com/d4rkd0s/WF-RAC) | Node-RED flows. Additional confirmation of JSON payload structure and enrollment flow. |
| 6 | [blues-sechseck/Mitsubishi-WF-RAC-Integration](https://github.com/blues-sechseck/Mitsubishi-WF-RAC-Integration) — `docs/wf-rac-module-reference.md` | Account management V2: V2 envelope for write commands, firmware rule for choosing V1/V2, result codes 2/20, no `deleteAccountInfo` under V2; `operatorId` `"aws"` accepted unregistered on `WF-RAC-HTTPS` 025. |
| 7 | [blues-sechseck/pywfrac](https://github.com/blues-sechseck/pywfrac) | Protocol library of the above; confirmed that `opemode` is a top-level request field and the registration fallback on result 10/20. |

---

## openHAB

| # | Source | Role |
|---|--------|------|
| 8 | [openHAB core 5.2.x](https://github.com/openhab/openhab-core) — *EPL-2.0* | APIs the binding compiles against (thing handlers, bridge, discovery, inbox, storage, mDNS). |
| 9 | [openHAB add-ons parent POM](https://github.com/openhab/openhab-addons) — *EPL-2.0* | Build (`org.openhab.addons.reactor.bundles`) and the static code analysis rules in `tools/static-code-analysis/`. |
| 10 | [Gson](https://github.com/google/gson) — *Apache-2.0* | JSON handling (provided by openHAB at runtime). |

---

## Security Note

The WF-RAC firmware uses a self-signed TLS certificate on port 51443. All community
implementations switch certificate verification off for these connections because the
firmware certificate cannot be replaced (confirmed by references 3, 4 and 5). The binding
does the same, for these connections only.

---

This project is released under the **MIT licence** (see [LICENSE](LICENSE)).
