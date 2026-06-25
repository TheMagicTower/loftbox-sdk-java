package net.loftbox.examples;

import net.loftbox.sdk.LoftBoxClient;
import net.loftbox.sdk.SendMessageParams;

import java.util.List;

/**
 * Spring Boot 사용 예제(개념 코드).
 *
 * <p>{@code loftbox-spring-boot-starter} 를 의존에 추가하고 {@code application.yml} 에
 * {@code loftbox.api-key} 만 넣으면 {@link LoftBoxClient} 빈이 자동 주입된다. 이 예제는 starter 가
 * 클래스패스에 없어도 컴파일되도록 spring 어노테이션 없이 주입 형태만 보여준다.
 *
 * <pre>{@code
 * @Service
 * public class MailService {
 *   private final LoftBoxClient client; // 자동 주입
 *   public MailService(LoftBoxClient client) { this.client = client; }
 *   public void notifyUser(String mailboxId, String to) {
 *     client.messages().send(SendMessageParams.builder()
 *         .mailboxId(mailboxId).to(List.of(to)).subject("알림").bodyText("내용").build());
 *   }
 * }
 * }</pre>
 */
public final class SpringBootExample {

  private final LoftBoxClient client;

  public SpringBootExample(LoftBoxClient client) {
    this.client = client;
  }

  public void notifyUser(String mailboxId, String to) {
    client
        .messages()
        .send(
            SendMessageParams.builder()
                .mailboxId(mailboxId)
                .to(List.of(to))
                .subject("알림")
                .bodyText("내용")
                .build());
  }
}
