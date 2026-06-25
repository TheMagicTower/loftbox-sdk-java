package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 도메인 검증 상태. inbound/outbound/nextActions 는 임의 JSON 구조라 Object 로 둔다. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DomainStatus(
    @JsonProperty("domain") String domain,
    @JsonProperty("status") String status,
    @JsonProperty("inbound") Object inbound,
    @JsonProperty("outbound") Object outbound,
    @JsonProperty("next_actions") Object nextActions
) {}
