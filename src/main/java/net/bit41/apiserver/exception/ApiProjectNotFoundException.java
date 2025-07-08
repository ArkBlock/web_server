package net.bit41.apiserver.exception;

public class ApiProjectNotFoundException extends RuntimeException {
  public ApiProjectNotFoundException(String message) {
    super(message);
  }
}
