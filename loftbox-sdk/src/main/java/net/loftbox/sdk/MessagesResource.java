package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 메시지 리소스. */
public final class MessagesResource {

  private final LoftBoxClient c;

  MessagesResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 메시지 발송. idempotencyKey 가 있으면 Idempotency-Key 헤더로 전송된다. */
  public Message send(SendMessageParams params) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("mailbox_id", params.mailboxId);
    body.put("to", params.to != null ? params.to : List.of());
    body.put("subject", params.subject);
    body.put("body_text", params.bodyText);
    body.put("body_html", params.bodyHtml);
    body.put("body_markdown", params.bodyMarkdown);
    body.put("cc", params.cc != null ? params.cc : List.of());
    body.put("in_reply_to", params.inReplyTo);
    body.put("references", params.references != null ? params.references : List.of());
    body.put("metadata", params.metadata);
    body.put("attachments", params.attachments != null ? params.attachments : List.of());
    body.put("send_at", params.sendAt);

    LoftBoxClient.RequestOptions opts = new LoftBoxClient.RequestOptions().json(body);
    if (params.idempotencyKey != null && !params.idempotencyKey.isEmpty()) {
      opts.header("Idempotency-Key", params.idempotencyKey);
    }
    return c.request("POST", "/v1/messages", opts, Message.class);
  }

  /** ID 로 메시지 조회. */
  public Message get(String messageId) {
    return c.request(
        "GET", "/v1/messages/" + LoftBoxClient.pathEscape(messageId), null, Message.class);
  }

  /** 메시지 목록을 필터/페이지네이션으로 조회. */
  public Page<Message> list(ListMessagesParams params) {
    ListMessagesParams p = params != null ? params : ListMessagesParams.none();
    Map<String, Object> q = new LinkedHashMap<>();
    q.put("mailbox_id", p.mailboxId);
    q.put("direction", p.direction);
    q.put("status", p.status);
    q.put("label", p.label);
    q.put("q", p.q);
    q.put("limit", p.limit);
    q.put("cursor", p.cursor);
    return c.requestPage(
        "GET", "/v1/messages", new LoftBoxClient.RequestOptions().query(q), Message.class);
  }

  /** 메시지에 라벨 추가. */
  public Message addLabels(String messageId, List<String> labels) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("labels", labels != null ? labels : List.of());
    return c.request(
        "POST",
        "/v1/messages/" + LoftBoxClient.pathEscape(messageId) + "/labels",
        new LoftBoxClient.RequestOptions().json(body),
        Message.class);
  }

  /** 메시지에서 라벨 하나 제거. */
  public Message removeLabel(String messageId, String label) {
    return c.request(
        "DELETE",
        "/v1/messages/"
            + LoftBoxClient.pathEscape(messageId)
            + "/labels/"
            + LoftBoxClient.pathEscape(label),
        null,
        Message.class);
  }

  /** 승인 대기 메시지 승인. */
  public Message approve(String messageId, String reason) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("reason", reason);
    return c.request(
        "POST",
        "/v1/messages/" + LoftBoxClient.pathEscape(messageId) + "/approve",
        new LoftBoxClient.RequestOptions().json(body),
        Message.class);
  }

  /** 승인 대기 메시지 거부. */
  public Message reject(String messageId, String reason) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("reason", reason);
    return c.request(
        "POST",
        "/v1/messages/" + LoftBoxClient.pathEscape(messageId) + "/reject",
        new LoftBoxClient.RequestOptions().json(body),
        Message.class);
  }
}
