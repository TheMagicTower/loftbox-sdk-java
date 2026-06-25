package net.loftbox.sdk;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoftBoxClientTest {

  private WireMockServer server;
  private LoftBoxClient client;

  @BeforeEach
  void setUp() {
    server = new WireMockServer(options().dynamicPort());
    server.start();
    client =
        LoftBoxClient.builder()
            .apiKey("test-key")
            .baseUrl("http://localhost:" + server.port())
            .build();
  }

  @AfterEach
  void tearDown() {
    server.stop();
  }

  @Test
  void apiKeyIsRequired() {
    assertThrows(IllegalArgumentException.class, () -> LoftBoxClient.builder().build());
  }

  @Test
  void sendBuildsBodyAndHeaders() {
    server.stubFor(
        post(urlEqualTo("/v1/messages"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withHeader("x-request-id", "req-123")
                    .withBody("{\"id\":\"msg_1\",\"status\":\"queued\"}")));

    Message msg =
        client
            .messages()
            .send(
                SendMessageParams.builder()
                    .mailboxId("mb_1")
                    .to(List.of("a@example.com"))
                    .subject("hello")
                    .bodyText("hi there")
                    .idempotencyKey("idem-1")
                    .build());

    assertEquals("msg_1", msg.id());
    assertEquals("queued", msg.status());

    server.verify(
        postRequestedFor(urlEqualTo("/v1/messages"))
            .withHeader("Authorization", equalTo("Bearer test-key"))
            .withHeader("Accept", equalTo("application/json"))
            .withHeader("User-Agent", equalTo("loftbox-java/0.1.0"))
            .withHeader("Content-Type", containing("application/json"))
            .withHeader("Idempotency-Key", equalTo("idem-1"))
            .withRequestBody(matchingJsonPath("$.mailbox_id", equalTo("mb_1")))
            .withRequestBody(matchingJsonPath("$.subject", equalTo("hello")))
            .withRequestBody(matchingJsonPath("$.body_text", equalTo("hi there")))
            .withRequestBody(matchingJsonPath("$.to[0]", equalTo("a@example.com")))
            // 미설정 옵션 필드는 명시적 null/[] 로 직렬화(TS 미러).
            .withRequestBody(equalToJson("{\"body_html\":null,\"cc\":[]}", true, true)));
  }

  @Test
  void pageWithObjectShape() {
    server.stubFor(
        get(urlPathEqualTo("/v1/agents"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        "{\"data\":[{\"id\":\"ag_1\",\"name\":\"A\"},{\"id\":\"ag_2\",\"name\":\"B\"}],"
                            + "\"next_cursor\":\"cur_2\"}")));

    Page<Agent> page = client.agents().list(50, null);
    assertEquals(2, page.data().size());
    assertEquals("ag_1", page.data().get(0).id());
    assertEquals("cur_2", page.nextCursor());

    server.verify(getRequestedFor(urlPathEqualTo("/v1/agents")).withQueryParam("limit", equalTo("50")));
  }

  @Test
  void pageWithBareArrayShape() {
    // 서버가 배열을 직접 반환하면 next_cursor=null 페이지로 감싼다(TS page() 미러).
    server.stubFor(
        get(urlPathEqualTo("/v1/domains"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("[{\"id\":\"dm_1\",\"domain\":\"x.com\"}]")));

    Page<Domain> page = client.domains().list();
    assertEquals(1, page.data().size());
    assertEquals("x.com", page.data().get(0).domain());
    assertNull(page.nextCursor());
  }

  @Test
  void injectionScoreDeserialization() {
    // #369 injection_score(Double) + injection_categories(List<String>) 역직렬화.
    server.stubFor(
        get(urlPathEqualTo("/v1/messages/msg_9"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        "{\"id\":\"msg_9\",\"direction\":\"inbound\",\"injection_score\":0.87,"
                            + "\"injection_categories\":[\"instruction_override\",\"data_exfil\"],"
                            + "\"extracted_text\":\"clean body\",\"server_added_field\":\"survives\"}")));

    Message msg = client.messages().get("msg_9");
    assertEquals(0.87, msg.injectionScore());
    assertEquals(List.of("instruction_override", "data_exfil"), msg.injectionCategories());
    assertEquals("clean body", msg.extractedText());
  }

  @Test
  void inboundRulesCrud() {
    // #370 create
    server.stubFor(
        post(urlEqualTo("/v1/inbound-rules"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        "{\"id\":\"ir_1\",\"rule_type\":\"block\",\"pattern_type\":\"domain\","
                            + "\"pattern\":\"spam.com\",\"mailbox_id\":null}")));

    InboundSenderRule rule =
        client
            .inboundRules()
            .create(
                InboundRuleCreateParams.builder()
                    .ruleType("block")
                    .patternType("domain")
                    .pattern("spam.com")
                    .build());
    assertEquals("ir_1", rule.id());
    assertEquals("block", rule.ruleType());
    assertEquals("domain", rule.patternType());
    assertNull(rule.mailboxId());

    server.verify(
        postRequestedFor(urlEqualTo("/v1/inbound-rules"))
            .withRequestBody(matchingJsonPath("$.rule_type", equalTo("block")))
            .withRequestBody(matchingJsonPath("$.pattern_type", equalTo("domain")))
            .withRequestBody(matchingJsonPath("$.pattern", equalTo("spam.com")))
            // mailboxId 미지정 = 명시적 null 전송(org 전체).
            .withRequestBody(equalToJson("{\"mailbox_id\":null}", true, true)));

    // list
    server.stubFor(
        get(urlPathEqualTo("/v1/inbound-rules"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"data\":[{\"id\":\"ir_1\",\"rule_type\":\"block\"}],\"next_cursor\":null}")));

    Page<InboundSenderRule> page = client.inboundRules().list("mb_1", 10, null);
    assertEquals(1, page.data().size());
    server.verify(
        getRequestedFor(urlPathEqualTo("/v1/inbound-rules"))
            .withQueryParam("mailbox_id", equalTo("mb_1"))
            .withQueryParam("limit", equalTo("10")));

    // delete
    server.stubFor(delete(urlEqualTo("/v1/inbound-rules/ir_1")).willReturn(aResponse().withStatus(204)));
    client.inboundRules().remove("ir_1");
    server.verify(deleteRequestedFor(urlEqualTo("/v1/inbound-rules/ir_1")));
  }

  @Test
  void authenticationErrorMapping() {
    server.stubFor(
        get(urlPathEqualTo("/v1/agents"))
            .willReturn(
                aResponse()
                    .withStatus(401)
                    .withHeader("x-request-id", "req-401")
                    .withBody("{\"error\":{\"message\":\"invalid key\"}}")));

    AuthenticationException ex =
        assertThrows(AuthenticationException.class, () -> client.agents().list());
    assertEquals(401, ex.statusCode());
    assertEquals("invalid key", ex.getMessage());
    assertEquals("req-401", ex.requestId());
  }

  @Test
  void notFoundErrorMapping() {
    server.stubFor(
        get(urlPathEqualTo("/v1/messages/missing"))
            .willReturn(aResponse().withStatus(404).withBody("{\"error\":{\"message\":\"no msg\"}}")));

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> client.messages().get("missing"));
    assertEquals(404, ex.statusCode());
    assertEquals("no msg", ex.getMessage());
  }

  @Test
  void validationErrorMapping() {
    server.stubFor(
        post(urlEqualTo("/v1/domains"))
            .willReturn(aResponse().withStatus(422).withBody("{\"error\":{\"message\":\"bad domain\"}}")));

    ValidationException ex =
        assertThrows(ValidationException.class, () -> client.domains().create("???"));
    assertEquals(422, ex.statusCode());
    assertEquals("bad domain", ex.getMessage());
  }

  @Test
  void rateLimitErrorWithBodyRetryAfter() {
    server.stubFor(
        get(urlPathEqualTo("/v1/agents"))
            .willReturn(
                aResponse()
                    .withStatus(429)
                    .withBody("{\"error\":{\"message\":\"slow down\",\"retry_after\":42}}")));

    RateLimitException ex = assertThrows(RateLimitException.class, () -> client.agents().list());
    assertEquals(429, ex.statusCode());
    assertEquals(42, ex.retryAfterSecs());
  }

  @Test
  void rateLimitErrorWithHeaderRetryAfter() {
    // Retry-After 헤더가 바디보다 우선 적용(TS 미러).
    server.stubFor(
        get(urlPathEqualTo("/v1/agents"))
            .willReturn(
                aResponse()
                    .withStatus(429)
                    .withHeader("Retry-After", "17")
                    .withBody("{\"error\":{\"message\":\"slow\"}}")));

    RateLimitException ex = assertThrows(RateLimitException.class, () -> client.agents().list());
    assertEquals(17, ex.retryAfterSecs());
  }

  @Test
  void presignedUrlReturnsMap() {
    server.stubFor(
        get(urlEqualTo("/v1/attachments/att_1/url"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"url\":\"https://cdn/x\",\"expires_in\":3600}")));

    Map<String, Object> out = client.attachments().presignedUrl("att_1");
    assertEquals("https://cdn/x", out.get("url"));
    assertNotNull(out.get("expires_in"));
  }

  @Test
  void removeLabelUsesDelete() {
    server.stubFor(
        delete(urlEqualTo("/v1/messages/msg_1/labels/urgent"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"id\":\"msg_1\"}")));

    Message msg = client.messages().removeLabel("msg_1", "urgent");
    assertEquals("msg_1", msg.id());
    server.verify(deleteRequestedFor(urlEqualTo("/v1/messages/msg_1/labels/urgent")));
  }

  @Test
  void ackInboxPostsMessageIds() {
    server.stubFor(post(urlEqualTo("/v1/mailboxes/mb_1/inbox/ack")).willReturn(aResponse().withStatus(200)));
    client.mailboxes().ackInbox("mb_1", List.of("m1", "m2"));
    server.verify(
        postRequestedFor(urlEqualTo("/v1/mailboxes/mb_1/inbox/ack"))
            .withRequestBody(matchingJsonPath("$.message_ids[0]", equalTo("m1")))
            .withRequestBody(matchingJsonPath("$.message_ids[1]", equalTo("m2"))));
  }

  @Test
  void listMessagesAppliesFilters() {
    server.stubFor(
        get(urlPathEqualTo("/v1/messages"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"data\":[],\"next_cursor\":null}")));

    client
        .messages()
        .list(
            ListMessagesParams.builder()
                .mailboxId("mb_1")
                .direction("inbound")
                .status("received")
                .limit(25)
                .build());

    server.verify(
        getRequestedFor(urlPathEqualTo("/v1/messages"))
            .withQueryParam("mailbox_id", equalTo("mb_1"))
            .withQueryParam("direction", equalTo("inbound"))
            .withQueryParam("status", equalTo("received"))
            .withQueryParam("limit", equalTo("25")));
    assertTrue(true);
  }
}
