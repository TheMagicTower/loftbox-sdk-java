package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 발송 억제 항목. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Suppression(
    @JsonProperty("id") String id,
    @JsonProperty("address") String address,
    @JsonProperty("reason") String reason,
    @JsonProperty("created_at") String createdAt
) {}
