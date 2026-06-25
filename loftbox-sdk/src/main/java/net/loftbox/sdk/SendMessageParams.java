package net.loftbox.sdk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * {@code messages.send(...)} 옵션. builder 로 구성한다.
 *
 * <pre>{@code
 * SendMessageParams.builder()
 *     .mailboxId("mb_1")
 *     .to(List.of("a@example.com"))
 *     .subject("hi")
 *     .bodyText("hello")
 *     .build();
 * }</pre>
 */
public final class SendMessageParams {

  final String mailboxId;
  final List<String> to;
  final String subject;
  final String bodyText;
  final String bodyHtml;
  final String bodyMarkdown;
  final List<String> cc;
  final String inReplyTo;
  final List<String> references;
  final Map<String, Object> metadata;
  final List<Map<String, Object>> attachments;
  final String sendAt;
  final String idempotencyKey;

  private SendMessageParams(Builder b) {
    this.mailboxId = b.mailboxId;
    this.to = b.to;
    this.subject = b.subject;
    this.bodyText = b.bodyText;
    this.bodyHtml = b.bodyHtml;
    this.bodyMarkdown = b.bodyMarkdown;
    this.cc = b.cc;
    this.inReplyTo = b.inReplyTo;
    this.references = b.references;
    this.metadata = b.metadata;
    this.attachments = b.attachments;
    this.sendAt = b.sendAt;
    this.idempotencyKey = b.idempotencyKey;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String mailboxId;
    private List<String> to = new ArrayList<>();
    private String subject;
    private String bodyText;
    private String bodyHtml;
    private String bodyMarkdown;
    private List<String> cc;
    private String inReplyTo;
    private List<String> references;
    private Map<String, Object> metadata;
    private List<Map<String, Object>> attachments;
    private String sendAt;
    private String idempotencyKey;

    public Builder mailboxId(String mailboxId) {
      this.mailboxId = mailboxId;
      return this;
    }

    public Builder to(List<String> to) {
      this.to = to;
      return this;
    }

    public Builder subject(String subject) {
      this.subject = subject;
      return this;
    }

    public Builder bodyText(String bodyText) {
      this.bodyText = bodyText;
      return this;
    }

    public Builder bodyHtml(String bodyHtml) {
      this.bodyHtml = bodyHtml;
      return this;
    }

    public Builder bodyMarkdown(String bodyMarkdown) {
      this.bodyMarkdown = bodyMarkdown;
      return this;
    }

    public Builder cc(List<String> cc) {
      this.cc = cc;
      return this;
    }

    public Builder inReplyTo(String inReplyTo) {
      this.inReplyTo = inReplyTo;
      return this;
    }

    public Builder references(List<String> references) {
      this.references = references;
      return this;
    }

    public Builder metadata(Map<String, Object> metadata) {
      this.metadata = metadata;
      return this;
    }

    public Builder attachments(List<Map<String, Object>> attachments) {
      this.attachments = attachments;
      return this;
    }

    /** RFC3339 미래 시각 — 예약발송. */
    public Builder sendAt(String sendAt) {
      this.sendAt = sendAt;
      return this;
    }

    /** 중복 발송 방지 멱등 키 → Idempotency-Key 헤더. */
    public Builder idempotencyKey(String idempotencyKey) {
      this.idempotencyKey = idempotencyKey;
      return this;
    }

    public SendMessageParams build() {
      return new SendMessageParams(this);
    }
  }
}
