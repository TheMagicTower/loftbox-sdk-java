package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 메일박스. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Mailbox(
    @JsonProperty("id") String id,
    @JsonProperty("agent_id") String agentId,
    @JsonProperty("address") String address,
    @JsonProperty("display_name") String displayName,
    @JsonProperty("active") Boolean active,
    @JsonProperty("created_at") String createdAt
) {}
