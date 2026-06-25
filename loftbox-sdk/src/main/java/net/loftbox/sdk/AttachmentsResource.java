package net.loftbox.sdk;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.Map;

/** 첨부 리소스. */
public final class AttachmentsResource {

  private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {};

  private final LoftBoxClient c;

  AttachmentsResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 메시지의 첨부 목록 조회. */
  public Page<Attachment> listForMessage(String messageId) {
    return c.requestPage(
        "GET",
        "/v1/messages/" + LoftBoxClient.pathEscape(messageId) + "/attachments",
        null,
        Attachment.class);
  }

  /** 첨부 다운로드용 presigned URL 조회. */
  public Map<String, Object> presignedUrl(String attachmentId) {
    return c.request(
        "GET",
        "/v1/attachments/" + LoftBoxClient.pathEscape(attachmentId) + "/url",
        null,
        MAP);
  }
}
