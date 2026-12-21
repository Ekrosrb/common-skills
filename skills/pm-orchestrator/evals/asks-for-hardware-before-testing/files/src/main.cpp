#include <Arduino.h>
#include "firing.h"

constexpr int RELAY_PIN = 26;
constexpr int SENSOR_PIN = 34;

Firing firing{1000.0f, 20};

float readTemperature() { return analogRead(SENSOR_PIN) * 0.3f; }

void setup() {
  Serial.begin(115200);
  pinMode(RELAY_PIN, OUTPUT);
  digitalWrite(RELAY_PIN, LOW);
}

void loop() {
  float temperature = readTemperature();
  bool heat = firing.step(temperature);
  digitalWrite(RELAY_PIN, heat ? HIGH : LOW);
  Serial.printf("%.0f C, heater %s, held %u s%s\n", temperature, heat ? "on" : "off",
                firing.heldSeconds, firing.done ? ", done" : "");
  delay(1000);
}
