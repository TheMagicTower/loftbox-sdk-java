package net.loftbox.sdk;

/**
 * #370 {@code inboundRules.create(...)} 옵션.
 *
 * <p>{@code ruleType}=allow|block, {@code patternType}=address|domain. {@code mailboxId} 미지정 =
 * org 전체. block 매치 또는 allow 리스트 미매치 발신자는 수신 거부.
 */
public final class InboundRuleCreateParams {

  final String ruleType;
  final String patternType;
  final String pattern;
  final String mailboxId;

  private InboundRuleCreateParams(Builder b) {
    this.ruleType = b.ruleType;
    this.patternType = b.patternType;
    this.pattern = b.pattern;
    this.mailboxId = b.mailboxId;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String ruleType;
    private String patternType;
    private String pattern;
    private String mailboxId;

    public Builder ruleType(String ruleType) {
      this.ruleType = ruleType;
      return this;
    }

    public Builder patternType(String patternType) {
      this.patternType = patternType;
      return this;
    }

    public Builder pattern(String pattern) {
      this.pattern = pattern;
      return this;
    }

    public Builder mailboxId(String mailboxId) {
      this.mailboxId = mailboxId;
      return this;
    }

    public InboundRuleCreateParams build() {
      return new InboundRuleCreateParams(this);
    }
  }
}
