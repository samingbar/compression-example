package dev.example.temporal.activity;

import dev.example.temporal.api.GreetingApiClient;

public final class GreetingActivitiesImpl implements GreetingActivities {
  private final GreetingApiClient apiClient;

  public GreetingActivitiesImpl(GreetingApiClient apiClient) {
    this.apiClient = apiClient;
  }

  @Override
  public String fetchGreeting(String message) {
    return apiClient.fetchGreeting(message);
  }
}
