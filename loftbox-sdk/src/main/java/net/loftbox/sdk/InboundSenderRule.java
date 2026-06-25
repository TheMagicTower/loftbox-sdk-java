package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * #370 인바운드 발신자 allow/block 규칙 — 수신 통제.
 *
 * <p>{@code mailboxId} 가 null 이면 org 전체 메일박스에 적용. {@code ruleType} 은 "allow"|"block",
 * {@code patternType} 은 "address"(정확 주소)|"domain".
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InboundSenderRule(
    @JsonProperty("id") String id,
    @JsonProperty("mailbox_id") String mailboxId,
    @JsonProperty("rule_type") String ruleType,
    @JsonProperty("pattern_type") String patternType,
    @JsonProperty("pattern") String pattern,
    @JsonProperty("created_at") String createdAt
) {}
