package net.loftbox.sdk.spring;

import net.loftbox.sdk.LoftBoxClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class LoftBoxAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(LoftBoxAutoConfiguration.class));

  @Test
  void registersClientWhenApiKeyPresent() {
    runner
        .withPropertyValues("loftbox.api-key=lb_test", "loftbox.base-url=https://example.test")
        .run(
            ctx -> {
              assertThat(ctx).hasSingleBean(LoftBoxClient.class);
              assertThat(ctx).hasSingleBean(LoftBoxProperties.class);
              assertThat(ctx.getBean(LoftBoxProperties.class).getApiKey()).isEqualTo("lb_test");
            });
  }

  @Test
  void noClientWhenApiKeyMissing() {
    runner.run(ctx -> assertThat(ctx).doesNotHaveBean(LoftBoxClient.class));
  }

  @Test
  void backsOffWhenUserClientPresent() {
    runner
        .withPropertyValues("loftbox.api-key=lb_test")
        .withUserConfiguration(CustomClientConfig.class)
        .run(
            ctx -> {
              assertThat(ctx).hasSingleBean(LoftBoxClient.class);
              assertThat(ctx.getBean(LoftBoxClient.class))
                  .isSameAs(ctx.getBean("customClient"));
            });
  }

  static class CustomClientConfig {
    @org.springframework.context.annotation.Bean
    LoftBoxClient customClient() {
      return LoftBoxClient.builder().apiKey("custom").build();
    }
  }
}
