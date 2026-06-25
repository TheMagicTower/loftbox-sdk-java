package net.loftbox.sdk;

/** {@code messages.list(...)} 필터/페이지네이션 옵션. 모두 선택. */
public final class ListMessagesParams {

  final String mailboxId;
  final String direction;
  final String status;
  final String label;
  final String q;
  final Integer limit;
  final String cursor;

  private ListMessagesParams(Builder b) {
    this.mailboxId = b.mailboxId;
    this.direction = b.direction;
    this.status = b.status;
    this.label = b.label;
    this.q = b.q;
    this.limit = b.limit;
    this.cursor = b.cursor;
  }

  /** 빈 필터. */
  public static ListMessagesParams none() {
    return builder().build();
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String mailboxId;
    private String direction;
    private String status;
    private String label;
    private String q;
    private Integer limit;
    private String cursor;

    public Builder mailboxId(String mailboxId) {
      this.mailboxId = mailboxId;
      return this;
    }

    public Builder direction(String direction) {
      this.direction = direction;
      return this;
    }

    public Builder status(String status) {
      this.status = status;
      return this;
    }

    public Builder label(String label) {
      this.label = label;
      return this;
    }

    public Builder q(String q) {
      this.q = q;
      return this;
    }

    public Builder limit(Integer limit) {
      this.limit = limit;
      return this;
    }

    public Builder cursor(String cursor) {
      this.cursor = cursor;
      return this;
    }

    public ListMessagesParams build() {
      return new ListMessagesParams(this);
    }
  }
}
