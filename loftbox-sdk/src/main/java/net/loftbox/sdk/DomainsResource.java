package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/** 도메인 리소스. */
public final class DomainsResource {

  private final LoftBoxClient c;

  DomainsResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 발송 도메인 등록. */
  public Domain create(String domain) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("domain", domain);
    return c.request(
        "POST", "/v1/domains", new LoftBoxClient.RequestOptions().json(body), Domain.class);
  }

  /** 도메인 목록 조회. */
  public Page<Domain> list() {
    return c.requestPage("GET", "/v1/domains", null, Domain.class);
  }

  /** 도메인 검증 상태 조회. */
  public DomainStatus status(String domainId) {
    return c.request(
        "GET",
        "/v1/domains/" + LoftBoxClient.pathEscape(domainId) + "/status",
        null,
        DomainStatus.class);
  }
}
