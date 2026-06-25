package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 웹훅 리소스. */
public final class WebhooksResource {

  private final LoftBoxClient c;

  WebhooksResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 에이전트에 웹훅 등록. 응답의 secret 은 1회만 반환된다. */
  public Webhook create(String agentId, String url, List<String> eventTypes) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("url", url);
    body.put("event_types", eventTypes != null ? eventTypes : List.of());
    return c.request(
        "POST",
        "/v1/agents/" + LoftBoxClient.pathEscape(agentId) + "/webhooks",
        new LoftBoxClient.RequestOptions().json(body),
        Webhook.class);
  }
}
