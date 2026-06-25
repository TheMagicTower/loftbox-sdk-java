package net.loftbox.sdk;

/** 409 — 멱등/상태 충돌. */
public class ConflictException extends LoftBoxException {
  public ConflictException(String message, Integer statusCode, Object body, String requestId) {
    super(message, statusCode, body, requestId);
  }
}
