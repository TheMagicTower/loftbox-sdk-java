package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/** 에이전트 정체성 리소스. */
public final class AgentsResource {

  private final LoftBoxClient c;

  AgentsResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 에이전트 생성. */
  public Agent create(AgentCreateParams params) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("name", params.name);
    body.put("slug", params.slug);
    body.put("description", params.description);
    body.put("purpose", params.purpose);
    body.put("external_id", params.externalId);
    body.put("owner_label", params.ownerLabel);
    body.put("metadata", params.metadata);
    return c.request("POST", "/v1/agents", new LoftBoxClient.RequestOptions().json(body), Agent.class);
  }

  /** ID 로 에이전트 조회. */
  public Agent get(String agentId) {
    return c.request(
        "GET", "/v1/agents/" + LoftBoxClient.pathEscape(agentId), null, Agent.class);
  }

  /** 에이전트 목록을 페이지네이션으로 조회. */
  public Page<Agent> list(Integer limit, String cursor) {
    Map<String, Object> q = new LinkedHashMap<>();
    q.put("limit", limit);
    q.put("cursor", cursor);
    return c.requestPage("GET", "/v1/agents", new LoftBoxClient.RequestOptions().query(q), Agent.class);
  }

  /** 필터 없이 에이전트 목록 조회. */
  public Page<Agent> list() {
    return list(null, null);
  }
}
