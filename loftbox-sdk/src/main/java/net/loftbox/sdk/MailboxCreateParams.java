package net.loftbox.sdk;

/** {@code mailboxes.create(agentId, ...)} 옵션. localPart 필수. */
public final class MailboxCreateParams {

  final String localPart;
  final String domainId;
  final String displayName;
  final String webhookUrl;
  final Integer retentionDays;

  private MailboxCreateParams(Builder b) {
    this.localPart = b.localPart;
    this.domainId = b.domainId;
    this.displayName = b.displayName;
    this.webhookUrl = b.webhookUrl;
    this.retentionDays = b.retentionDays;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String localPart;
    private String domainId;
    private String displayName;
    private String webhookUrl;
    private Integer retentionDays;

    public Builder localPart(String localPart) {
      this.localPart = localPart;
      return this;
    }

    public Builder domainId(String domainId) {
      this.domainId = domainId;
      return this;
    }

    public Builder displayName(String displayName) {
      this.displayName = displayName;
      return this;
    }

    public Builder webhookUrl(String webhookUrl) {
      this.webhookUrl = webhookUrl;
      return this;
    }

    public Builder retentionDays(Integer retentionDays) {
      this.retentionDays = retentionDays;
      return this;
    }

    public MailboxCreateParams build() {
      return new MailboxCreateParams(this);
    }
  }
}
