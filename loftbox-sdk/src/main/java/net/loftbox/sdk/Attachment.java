package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 첨부. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Attachment(
    @JsonProperty("id") String id,
    @JsonProperty("filename") String filename,
    @JsonProperty("content_type") String contentType,
    @JsonProperty("size_bytes") Long sizeBytes
) {}
