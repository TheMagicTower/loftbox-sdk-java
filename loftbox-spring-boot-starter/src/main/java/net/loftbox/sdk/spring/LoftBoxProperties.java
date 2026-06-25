package net.loftbox.sdk.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * {@code loftbox.*} 설정 프로퍼티.
 *
 * <pre>
 * loftbox.api-key=lb_...
 * loftbox.base-url=https://api.loftbox.net
 * loftbox.timeout=30s
 * </pre>
 */
@ConfigurationProperties(prefix = "loftbox")
public class LoftBoxProperties {

  /** API 키(필수). */
  private String apiKey;

  /** API base URL. 기본 https://api.loftbox.net. */
  private String baseUrl;

  /** 요청 타임아웃. 기본 30s. */
  private Duration timeout;

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public Duration getTimeout() {
    return timeout;
  }

  public void setTimeout(Duration timeout) {
    this.timeout = timeout;
  }
}
