package net.loftbox.sdk;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.LinkedHashMap;
import java.util.Map;

/** 자가 가입 엔드포인트. */
public final class AuthResource {

  private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {};

  private final LoftBoxClient c;

  AuthResource(LoftBoxClient c) {
    this.c = c;
  }

  /** 조직 가입 시작(검증 토큰 발송). slug 가 null 이면 null 로 전송된다. */
  public Map<String, Object> signup(String email, String organizationName, String slug) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("email", email);
    body.put("organization_name", organizationName);
    body.put("slug", slug);
    return c.request("POST", "/v1/auth/signup", new LoftBoxClient.RequestOptions().json(body), MAP);
  }

  /** 발송된 검증 토큰으로 가입 완료. */
  public Map<String, Object> verifySignup(String email, String verificationToken) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("email", email);
    body.put("verification_token", verificationToken);
    return c.request(
        "POST", "/v1/auth/signup/verify", new LoftBoxClient.RequestOptions().json(body), MAP);
  }
}
