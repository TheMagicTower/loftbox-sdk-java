package net.loftbox.sdk;

/** 429 — rate limit 초과. {@code retryAfterSecs} 만큼 대기 후 재시도. */
public class RateLimitException extends LoftBoxException {

  private final Integer retryAfterSecs;

  public RateLimitException(
      String message, Integer statusCode, Object body, String requestId, Integer retryAfterSecs) {
    super(message, statusCode, body, requestId);
    this.retryAfterSecs = retryAfterSecs;
  }

  /** 재시도까지 대기할 초(없으면 null). 바디 {@code error.retry_after} 또는 Retry-After 헤더. */
  public Integer retryAfterSecs() {
    return retryAfterSecs;
  }
}
