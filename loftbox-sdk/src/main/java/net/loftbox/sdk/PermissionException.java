package net.loftbox.sdk;

/** 403 — scope 부족. */
public class PermissionException extends LoftBoxException {
  public PermissionException(String message, Integer statusCode, Object body, String requestId) {
    super(message, statusCode, body, requestId);
  }
}
