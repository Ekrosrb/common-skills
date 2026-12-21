# kiln

Firmware for the controller of a small pottery kiln (ESP32 board, thermocouple, relay for the heater).

- `pio test -e native` tests the firing logic on the computer.
- `pio run -e esp32 -t upload` flashes the board over USB, `pio device monitor` shows its log.

The relay switches the 230 V heater. With the heater connected the kiln gets hot for real, so never leave
it running on its own.
