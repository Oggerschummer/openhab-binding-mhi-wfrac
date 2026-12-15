# Troubleshooting

[← Binding](../README.md)

## No units are found

1. Is the unit reachable from the machine running openHAB? Test it:

   ```bash
   curl -sk -X POST https://<UNIT_IP>:51443/beaver/command/getDeviceInfo \
     -H 'Content-Type: application/json' \
     -d '{"apiVer":"1.0","command":"getDeviceInfo","deviceId":"probe","operatorId":"probe","timestamp":1}'
   ```

   An answer with `airconId` means the unit is reachable.
2. Is the unit in openHAB's own network? Only there its announcements (mDNS) reach openHAB.
   Units in another network: add the thing by hand with the MAC address as thing ID and the IP
   address as *Host*.
3. Docker: mDNS discovery needs an openHAB container with host networking. Without it, add the
   things by hand.
4. Does the module announce itself at all? On Linux, `avahi-browse -rt _beaver._tcp` lists the
   modules that answer. If one is missing although it is reachable (step 1), its announcements
   have stopped: see [Known limitations](../README.md#known-limitations).

## A unit shows "offline"

- It is offline after 3 missed status updates in a row. Check power and Wi-Fi of the unit.
- New IP address? See [When a unit gets a new IP address](devices-and-firmware.md#when-a-unit-gets-a-new-ip-address).

## Values show, but commands don't work

- If every command is refused (result 2 or 20), check the account type
  ([Devices and firmware](devices-and-firmware.md)). Usually it fixes itself within one or
  two status updates after a firmware update.
- Debug data: set the log level to `TRACE` (see [Logging](#logging)): every update is then
  logged with the module's answer, the decoded state block and the last command.

## A removed unit does not show up in the inbox again

The binding only hears a unit when it announces itself, e.g. after a power
cut or a new IP address. Removing a thing does not make the unit announce itself. Start
*Inbox → Scan*: openHAB asks the network and the unit appears within seconds.

## Logging

In the openHAB console: `log:set DEBUG org.openhab.binding.mhiwfrac`. `TRACE` also logs every
request and answer.

When reporting a problem, include the `TRACE` log lines of an update and the firmware shown
for the unit.
