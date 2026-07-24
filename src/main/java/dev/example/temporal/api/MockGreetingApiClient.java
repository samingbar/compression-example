package dev.example.temporal.api;

public final class MockGreetingApiClient implements GreetingApiClient {
  @Override
  public String fetchGreeting(String message) {
    return "The mocked API received "
        + message.length()
        + " characters. "
        + "This repeated API response is also compressed by the codec. ".repeat(200);
  }
}
