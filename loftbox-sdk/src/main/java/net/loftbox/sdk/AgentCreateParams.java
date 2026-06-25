package net.loftbox.sdk;

import java.util.Map;

/** {@code agents.create(...)} 옵션. name/slug 필수, 나머지는 선택. */
public final class AgentCreateParams {

  final String name;
  final String slug;
  final String description;
  final String purpose;
  final String externalId;
  final String ownerLabel;
  final Map<String, Object> metadata;

  private AgentCreateParams(Builder b) {
    this.name = b.name;
    this.slug = b.slug;
    this.description = b.description;
    this.purpose = b.purpose;
    this.externalId = b.externalId;
    this.ownerLabel = b.ownerLabel;
    this.metadata = b.metadata;
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String name;
    private String slug;
    private String description;
    private String purpose;
    private String externalId;
    private String ownerLabel;
    private Map<String, Object> metadata;

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder slug(String slug) {
      this.slug = slug;
      return this;
    }

    public Builder description(String description) {
      this.description = description;
      return this;
    }

    public Builder purpose(String purpose) {
      this.purpose = purpose;
      return this;
    }

    public Builder externalId(String externalId) {
      this.externalId = externalId;
      return this;
    }

    public Builder ownerLabel(String ownerLabel) {
      this.ownerLabel = ownerLabel;
      return this;
    }

    public Builder metadata(Map<String, Object> metadata) {
      this.metadata = metadata;
      return this;
    }

    public AgentCreateParams build() {
      return new AgentCreateParams(this);
    }
  }
}
