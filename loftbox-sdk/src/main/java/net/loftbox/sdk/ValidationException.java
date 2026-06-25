package net.loftbox.sdk;

/** 400 / 422 — 요청 검증 실패. */
public class ValidationException extends LoftBoxException {
  public ValidationException(String message, Integer statusCode, Object body, String requestId) {
    super(message, statusCode, body, requestId);
  }
}
