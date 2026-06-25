package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/** 스레드 리소스. */
public final class ThreadsResource {

  private final LoftBoxClient c;

  ThreadsResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 스레드 목록을 필터/페이지네이션으로 조회. */
  public Page<Thread> list(String mailboxId, String q, Integer limit, String cursor) {
    Map<String, Object> query = new LinkedHashMap<>();
    query.put("mailbox_id", mailboxId);
    query.put("q", q);
    query.put("limit", limit);
    query.put("cursor", cursor);
    return c.requestPage(
        "GET", "/v1/threads", new LoftBoxClient.RequestOptions().query(query), Thread.class);
  }

  /** 필터 없이 스레드 목록 조회. */
  public Page<Thread> list() {
    return list(null, null, null, null);
  }

  /** 스레드의 메시지 목록 조회. */
  public Page<Message> listMessages(String threadId) {
    return c.requestPage(
        "GET",
        "/v1/threads/" + LoftBoxClient.pathEscape(threadId) + "/messages",
        null,
        Message.class);
  }
}
