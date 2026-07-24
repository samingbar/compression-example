package dev.example.temporal.activity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.example.temporal.api.GreetingApiClient;
import org.junit.jupiter.api.Test;

class GreetingActivitiesImplTest {
  @Test
  void delegatesToApiClient() {
    GreetingApiClient apiClient =
        message -> "mocked response for " + message;
    GreetingActivities activities = new GreetingActivitiesImpl(apiClient);

    assertEquals(
        "mocked response for hello",
        activities.fetchGreeting("hello"));
  }
}
