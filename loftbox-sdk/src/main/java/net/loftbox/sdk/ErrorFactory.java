package net.loftbox.sdk;

/** HTTP 상태 → 예외 매핑(TS errorForStatus 미러). */
final class ErrorFactory {

  private ErrorFactory() {}

  static LoftBoxException forStatus(
      int statusCode, String message, Object body, String requestId, Integer retryAfterSecs) {
    return switch (statusCode) {
      case 400, 422 -> new ValidationException(message, statusCode, body, requestId);
      case 401 -> new AuthenticationException(message, statusCode, body, requestId);
      case 403 -> new PermissionException(message, statusCode, body, requestId);
      case 404 -> new NotFoundException(message, statusCode, body, requestId);
      case 409 -> new ConflictException(message, statusCode, body, requestId);
      case 429 -> new RateLimitException(message, statusCode, body, requestId, retryAfterSecs);
      default -> new LoftBoxException(message, statusCode, body, requestId);
    };
  }
}
