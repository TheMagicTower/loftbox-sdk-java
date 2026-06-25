package net.loftbox.sdk;

/**
 * LoftBox SDK 의 기반 예외. HTTP 에러뿐 아니라 전송/직렬화 실패에도 던져진다.
 *
 * <p>{@code statusCode} 는 HTTP 응답이 있을 때만 채워진다(전송 실패 시 null).
 * {@code body} 는 파싱된 응답 본문(보통 {@code Map} 또는 {@code String}).
 * {@code requestId} 는 {@code x-request-id} 응답 헤더 값(있을 때).
 */
public class LoftBoxException extends RuntimeException {

  private final Integer statusCode;
  private final transient Object body;
  private final String requestId;

  public LoftBoxException(String message) {
    this(message, null, null, null, null);
  }

  public LoftBoxException(String message, Throwable cause) {
    this(message, null, null, null, cause);
  }

  public LoftBoxException(String message, Integer statusCode, Object body, String requestId) {
    this(message, statusCode, body, requestId, null);
  }

  public LoftBoxException(
      String message, Integer statusCode, Object body, String requestId, Throwable cause) {
    super(message, cause);
    this.statusCode = statusCode;
    this.body = body;
    this.requestId = requestId;
  }

  /** HTTP 상태 코드(전송 실패 시 null). */
  public Integer statusCode() {
    return statusCode;
  }

  /** 파싱된 응답 본문(보통 Map 또는 String, 없으면 null). */
  public Object body() {
    return body;
  }

  /** x-request-id 응답 헤더 값(없으면 null). */
  public String requestId() {
    return requestId;
  }
}
