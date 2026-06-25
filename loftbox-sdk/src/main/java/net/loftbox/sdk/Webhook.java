package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** 웹훅. {@code secret} 은 생성 응답에서 1회만 반환된다 — 즉시 저장, 로그 금지. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Webhook(
    @JsonProperty("id") String id,
    @JsonProperty("url") String url,
    @JsonProperty("event_types") List<String> eventTypes,
    @JsonProperty("secret") String secret
) {}
