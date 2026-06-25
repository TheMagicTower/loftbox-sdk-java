package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * cursor 페이지네이션 응답. {@code nextCursor} 가 null 이면 마지막 페이지.
 *
 * @param <T> 항목 타입
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Page<T>(
    @JsonProperty("data") List<T> data,
    @JsonProperty("next_cursor") String nextCursor
) {}
