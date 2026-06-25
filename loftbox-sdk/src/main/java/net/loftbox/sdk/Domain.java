package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 발송 도메인. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Domain(
    @JsonProperty("id") String id,
    @JsonProperty("domain") String domain,
    @JsonProperty("status") String status
) {}
