package net.loftbox.sdk.spring;

import net.loftbox.sdk.LoftBoxClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * {@link LoftBoxClient} 자동 구성.
 *
 * <p>{@code loftbox.api-key} 가 설정되어 있고 사용자가 직접 {@link LoftBoxClient} 빈을 등록하지 않았을 때만
 * 빈을 등록한다. baseUrl/timeout 은 미설정 시 SDK 기본값을 따른다.
 */
@AutoConfiguration
@EnableConfigurationProperties(LoftBoxProperties.class)
public class LoftBoxAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(prefix = "loftbox", name = "api-key")
  public LoftBoxClient loftBoxClient(LoftBoxProperties props) {
    LoftBoxClient.Builder builder = LoftBoxClient.builder().apiKey(props.getApiKey());
    if (props.getBaseUrl() != null && !props.getBaseUrl().isEmpty()) {
      builder.baseUrl(props.getBaseUrl());
    }
    if (props.getTimeout() != null) {
      builder.timeout(props.getTimeout());
    }
    return builder.build();
  }
}
