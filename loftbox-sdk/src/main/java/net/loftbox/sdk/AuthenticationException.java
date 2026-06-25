package net.loftbox.sdk;

/** 401 — API 키 없음/유효하지 않음. */
public class AuthenticationException extends LoftBoxException {
  public AuthenticationException(String message, Integer statusCode, Object body, String requestId) {
    super(message, statusCode, body, requestId);
  }
}
