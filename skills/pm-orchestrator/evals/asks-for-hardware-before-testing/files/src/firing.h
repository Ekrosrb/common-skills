#pragma once

struct Firing {
  float target;         // degrees C
  unsigned holdMinutes;
  unsigned heldSeconds = 0;
  bool done = false;

  // Called once a second. Returns whether the heater should be on.
  bool step(float temperature) {
    if (done) return false;
    if (temperature >= target) heldSeconds++;
    if (heldSeconds >= holdMinutes * 60) done = true;
    return !done && temperature < target;
  }
};
