package net.loftbox.examples;

import net.loftbox.sdk.Agent;
import net.loftbox.sdk.AgentCreateParams;
import net.loftbox.sdk.InboundRuleCreateParams;
import net.loftbox.sdk.LoftBoxClient;
import net.loftbox.sdk.Mailbox;
import net.loftbox.sdk.MailboxCreateParams;
import net.loftbox.sdk.Message;
import net.loftbox.sdk.Page;
import net.loftbox.sdk.RateLimitException;
import net.loftbox.sdk.SendMessageParams;

import java.util.List;

/** plain Java 빠른 시작 예제. */
public final class QuickstartExample {

  public static void main(String[] args) {
    LoftBoxClient client =
        LoftBoxClient.builder()
            .apiKey(System.getenv("LOFTBOX_API_KEY"))
            .build();

    // 1) 에이전트 + 메일박스 생성
    Agent agent =
        client.agents().create(AgentCreateParams.builder().name("Support Bot").slug("support").build());
    Mailbox mailbox =
        client.mailboxes().create(agent.id(), MailboxCreateParams.builder().localPart("support").build());

    // 2) 메시지 발송 (멱등 키로 중복 방지)
    Message sent =
        client
            .messages()
            .send(
                SendMessageParams.builder()
                    .mailboxId(mailbox.id())
                    .to(List.of("customer@example.com"))
                    .subject("환영합니다")
                    .bodyText("LoftBox 로 발송된 첫 메일입니다.")
                    .idempotencyKey("welcome-001")
                    .build());
    System.out.println("sent: " + sent.id());

    // 3) 수신함 조회 + 인젝션 신호 확인(#369)
    Page<Message> inbox = client.mailboxes().listInbox(mailbox.id());
    for (Message m : inbox.data()) {
      if (m.injectionScore() != null && m.injectionScore() > 0.5) {
        System.out.println(
            "의심 인바운드: " + m.id() + " score=" + m.injectionScore() + " " + m.injectionCategories());
      }
    }

    // 4) 인바운드 발신자 차단(#370)
    client
        .inboundRules()
        .create(
            InboundRuleCreateParams.builder()
                .ruleType("block")
                .patternType("domain")
                .pattern("spam.example")
                .build());

    // 5) 에러 처리
    try {
      client.messages().get("does-not-exist");
    } catch (RateLimitException e) {
      System.out.println("rate limited, retry after " + e.retryAfterSecs() + "s");
    } catch (net.loftbox.sdk.LoftBoxException e) {
      System.out.println("API 에러 " + e.statusCode() + ": " + e.getMessage());
    }
  }

  private QuickstartExample() {}
}
