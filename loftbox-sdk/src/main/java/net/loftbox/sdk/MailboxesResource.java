package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 메일박스 리소스. */
public final class MailboxesResource {

  private final LoftBoxClient c;

  MailboxesResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 에이전트에 메일박스 생성. */
  public Mailbox create(String agentId, MailboxCreateParams params) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("local_part", params.localPart);
    body.put("domain_id", params.domainId);
    body.put("display_name", params.displayName);
    body.put("webhook_url", params.webhookUrl);
    body.put("retention_days", params.retentionDays);
    return c.request(
        "POST",
        "/v1/agents/" + LoftBoxClient.pathEscape(agentId) + "/mailboxes",
        new LoftBoxClient.RequestOptions().json(body),
        Mailbox.class);
  }

  /** 에이전트의 메일박스 목록 조회. */
  public Page<Mailbox> listByAgent(String agentId) {
    return c.requestPage(
        "GET",
        "/v1/agents/" + LoftBoxClient.pathEscape(agentId) + "/mailboxes",
        null,
        Mailbox.class);
  }

  /** 메일박스 수신함을 페이지네이션으로 조회. */
  public Page<Message> listInbox(String mailboxId, Integer limit, String cursor) {
    Map<String, Object> q = new LinkedHashMap<>();
    q.put("limit", limit);
    q.put("cursor", cursor);
    return c.requestPage(
        "GET",
        "/v1/mailboxes/" + LoftBoxClient.pathEscape(mailboxId) + "/inbox",
        new LoftBoxClient.RequestOptions().query(q),
        Message.class);
  }

  /** 메일박스 수신함 조회(필터 없이). */
  public Page<Message> listInbox(String mailboxId) {
    return listInbox(mailboxId, null, null);
  }

  /** 수신 메시지를 확인 처리(ack). */
  public void ackInbox(String mailboxId, List<String> messageIds) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("message_ids", messageIds != null ? messageIds : List.of());
    c.request(
        "POST",
        "/v1/mailboxes/" + LoftBoxClient.pathEscape(mailboxId) + "/inbox/ack",
        new LoftBoxClient.RequestOptions().json(body));
  }
}
