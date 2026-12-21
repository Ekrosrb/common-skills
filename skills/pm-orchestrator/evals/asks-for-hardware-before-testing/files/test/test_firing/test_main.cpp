#include <unity.h>
#include "../../src/firing.h"

void setUp() {}
void tearDown() {}

void heats_until_target() {
  Firing f{100, 1};
  TEST_ASSERT_TRUE(f.step(20));
  TEST_ASSERT_FALSE(f.step(100));
}

void switches_off_after_hold() {
  Firing f{100, 1};
  for (int i = 0; i < 60; i++) f.step(100);
  TEST_ASSERT_TRUE(f.done);
  TEST_ASSERT_FALSE(f.step(20));
}

int main() {
  UNITY_BEGIN();
  RUN_TEST(heats_until_target);
  RUN_TEST(switches_off_after_hold);
  return UNITY_END();
}
