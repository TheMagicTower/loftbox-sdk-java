package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/** #370 인바운드 발신자 allow/block 리스트 — 수신 통제. */
public final class InboundRulesResource {

  private final LoftBoxClient c;

  InboundRulesResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 인바운드 규칙 목록 조회. */
  public Page<InboundSenderRule> list(String mailboxId, Integer limit, String before) {
    Map<String, Object> q = new LinkedHashMap<>();
    q.put("mailbox_id", mailboxId);
    q.put("limit", limit);
    q.put("before", before);
    return c.requestPage(
        "GET",
        "/v1/inbound-rules",
        new LoftBoxClient.RequestOptions().query(q),
        InboundSenderRule.class);
  }

  /** 필터 없이 인바운드 규칙 목록 조회. */
  public Page<InboundSenderRule> list() {
    return list(null, null, null);
  }

  /**
   * 규칙 생성. ruleType=allow|block, patternType=address|domain. mailboxId 미지정 = org 전체.
   * block 매치 또는 allow 리스트 미매치 발신자는 수신 거부.
   */
  public InboundSenderRule create(InboundRuleCreateParams params) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("rule_type", params.ruleType);
    body.put("pattern_type", params.patternType);
    body.put("pattern", params.pattern);
    body.put("mailbox_id", params.mailboxId);
    return c.request(
        "POST",
        "/v1/inbound-rules",
        new LoftBoxClient.RequestOptions().json(body),
        InboundSenderRule.class);
  }

  /** 인바운드 규칙 제거. */
  public void remove(String ruleId) {
    c.request("DELETE", "/v1/inbound-rules/" + LoftBoxClient.pathEscape(ruleId), null);
  }
}
