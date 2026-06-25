package net.loftbox.sdk;

/** 404 — 리소스 없음. */
public class NotFoundException extends LoftBoxException {
  public NotFoundException(String message, Integer statusCode, Object body, String requestId) {
    super(message, statusCode, body, requestId);
  }
}
