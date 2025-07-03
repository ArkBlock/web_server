package net.bit41.apiserver.exception;

public class ApiUserNotFoundException extends RuntimeException {
  public ApiUserNotFoundException(String message) {
    super(message);
  }
}
