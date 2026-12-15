# Third-party notices

The openHAB binding `mhi-wfrac` is licensed under the MIT License (see [LICENSE](LICENSE)).
It started as a Java port of [mqtt4mhi](https://github.com/Oggerschummer/mqtt4mhi) and
contains portions derived from the project below, which is also licensed under the MIT
License. Its copyright notice and license text follow, as that license requires.

## Mitsubishi-WF-RAC-Integration / pywfrac

- Source: <https://github.com/blues-sechseck/Mitsubishi-WF-RAC-Integration> (originally
  <https://github.com/jeatheak/Mitsubishi-WF-RAC-Integration>, `rac_parser.py`) and
  <https://github.com/blues-sechseck/pywfrac>
- Derived portions (through mqtt4mhi's `wfrac.py`):
  - the indoor and outdoor temperature lookup tables (`INDOOR_TEMP`, `OUTDOOR_TEMP` in
    `AirconStatCodec.java`),
  - the CRC16-CCITT routine and the `airconStat` encoding and decoding
    (`AirconStatCodec.java`).

```
MIT License

Copyright (c) 2022 jeatheak
Copyright (c) 2026 blues-sechseck

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
