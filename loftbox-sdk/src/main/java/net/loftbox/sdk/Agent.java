package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 에이전트 정체성. 서버가 추가 필드를 보내도 {@code @JsonIgnoreProperties} 로 생존한다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Agent(
    @JsonProperty("id") String id,
    @JsonProperty("slug") String slug,
    @JsonProperty("name") String name,
    @JsonProperty("description") String description,
    @JsonProperty("created_at") String createdAt
) {}
