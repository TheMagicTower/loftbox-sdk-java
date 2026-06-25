package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 메시지.
 *
 * <p>#369: {@code injectionScore}(0~1, 높을수록 의심) + {@code injectionCategories}
 * (instruction_override 등)는 인바운드 프롬프트-인젝션 휴리스틱 신호다 — 차단이 아니라 신호 전용.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Message(
    @JsonProperty("id") String id,
    @JsonProperty("public_id") String publicId,
    @JsonProperty("mailbox_id") String mailboxId,
    @JsonProperty("thread_id") String threadId,
    @JsonProperty("direction") String direction,
    @JsonProperty("status") String status,
    @JsonProperty("subject") String subject,
    @JsonProperty("body_text") String bodyText,
    @JsonProperty("body_html") String bodyHtml,
    @JsonProperty("body_markdown") String bodyMarkdown,
    /** #229 인용 제거된 수신 답장 본문. */
    @JsonProperty("extracted_text") String extractedText,
    /** #369 인바운드 프롬프트-인젝션 휴리스틱 점수(0~1). 신호 전용 — 차단 아님. */
    @JsonProperty("injection_score") Double injectionScore,
    /** #369 발화한 인젝션 카테고리(instruction_override 등). */
    @JsonProperty("injection_categories") List<String> injectionCategories,
    /** #236 라벨. */
    @JsonProperty("labels") List<String> labels,
    /** #241 예약발송 시각(RFC3339). */
    @JsonProperty("scheduled_at") String scheduledAt,
    @JsonProperty("sent_at") String sentAt,
    @JsonProperty("received_at") String receivedAt,
    @JsonProperty("created_at") String createdAt
) {}
