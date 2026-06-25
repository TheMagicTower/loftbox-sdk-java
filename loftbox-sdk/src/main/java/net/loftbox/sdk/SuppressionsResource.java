package net.loftbox.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/** 발송 억제 리소스. */
public final class SuppressionsResource {

  private final LoftBoxClient c;

  SuppressionsResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 억제 목록 조회. */
  public Page<Suppression> list(Integer limit, String before) {
    Map<String, Object> q = new LinkedHashMap<>();
    q.put("limit", limit);
    q.put("before", before);
    return c.requestPage(
        "GET", "/v1/suppressions", new LoftBoxClient.RequestOptions().query(q), Suppression.class);
  }

  /** 필터 없이 억제 목록 조회. */
  public Page<Suppression> list() {
    return list(null, null);
  }

  /** 주소를 억제 목록에 추가. */
  public Suppression create(String address) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("address", address);
    return c.request(
        "POST", "/v1/suppressions", new LoftBoxClient.RequestOptions().json(body), Suppression.class);
  }

  /** 억제 항목 제거. */
  public void remove(String suppressionId) {
    c.request("DELETE", "/v1/suppressions/" + LoftBoxClient.pathEscape(suppressionId), null);
  }
}
