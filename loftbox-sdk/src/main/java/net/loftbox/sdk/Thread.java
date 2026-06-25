package net.loftbox.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 스레드. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Thread(
    @JsonProperty("id") String id,
    @JsonProperty("mailbox_id") String mailboxId,
    @JsonProperty("subject") String subject,
    @JsonProperty("last_message_at") String lastMessageAt
) {}
