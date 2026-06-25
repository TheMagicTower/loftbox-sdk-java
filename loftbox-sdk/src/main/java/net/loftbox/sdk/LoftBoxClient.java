package net.loftbox.sdk;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * LoftBox API 클라이언트. HTTP 는 JDK {@link HttpClient}(의존 0), JSON 은 Jackson.
 *
 * <p>리소스 접근은 {@code client.messages().send(...)} 식이다. 빌더로 구성한다:
 *
 * <pre>{@code
 * LoftBoxClient client = LoftBoxClient.builder()
 *     .apiKey("lb_...")
 *     .build();
 * }</pre>
 */
public final class LoftBoxClient {

  static final String DEFAULT_BASE_URL = "https://api.loftbox.net";
  static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
  static final String USER_AGENT = "loftbox-java/0.1.0";

  private final String apiKey;
  private final String baseUrl;
  private final Duration timeout;
  private final HttpClient httpClient;
  private final ObjectMapper mapper;

  private final AuthResource auth;
  private final AgentsResource agents;
  private final MailboxesResource mailboxes;
  private final MessagesResource messages;
  private final ThreadsResource threads;
  private final WebhooksResource webhooks;
  private final DomainsResource domains;
  private final SuppressionsResource suppressions;
  private final InboundRulesResource inboundRules;
  private final AttachmentsResource attachments;

  private LoftBoxClient(Builder b) {
    if (b.apiKey == null || b.apiKey.isEmpty()) {
      throw new IllegalArgumentException("apiKey 는 필수입니다");
    }
    this.apiKey = b.apiKey;
    this.baseUrl = stripTrailingSlash(b.baseUrl != null ? b.baseUrl : DEFAULT_BASE_URL);
    this.timeout = b.timeout != null ? b.timeout : DEFAULT_TIMEOUT;
    this.httpClient =
        b.httpClient != null
            ? b.httpClient
            : HttpClient.newBuilder().connectTimeout(this.timeout).build();
    this.mapper =
        new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    this.auth = new AuthResource(this);
    this.agents = new AgentsResource(this);
    this.mailboxes = new MailboxesResource(this);
    this.messages = new MessagesResource(this);
    this.threads = new ThreadsResource(this);
    this.webhooks = new WebhooksResource(this);
    this.domains = new DomainsResource(this);
    this.suppressions = new SuppressionsResource(this);
    this.inboundRules = new InboundRulesResource(this);
    this.attachments = new AttachmentsResource(this);
  }

  public static Builder builder() {
    return new Builder();
  }

  public AuthResource auth() {
    return auth;
  }

  public AgentsResource agents() {
    return agents;
  }

  public MailboxesResource mailboxes() {
    return mailboxes;
  }

  public MessagesResource messages() {
    return messages;
  }

  public ThreadsResource threads() {
    return threads;
  }

  public WebhooksResource webhooks() {
    return webhooks;
  }

  public DomainsResource domains() {
    return domains;
  }

  public SuppressionsResource suppressions() {
    return suppressions;
  }

  public InboundRulesResource inboundRules() {
    return inboundRules;
  }

  public AttachmentsResource attachments() {
    return attachments;
  }

  // ---------------- transport ----------------

  /** 응답 본문을 {@code type} 으로 역직렬화하는 요청. */
  <T> T request(String method, String path, RequestOptions opts, Class<T> type) {
    return requestInternal(method, path, opts, mapper.constructType(type));
  }

  /** 응답 본문을 제네릭 {@code typeRef} 로 역직렬화하는 요청(예: Map). */
  <T> T request(String method, String path, RequestOptions opts, TypeReference<T> typeRef) {
    return requestInternal(method, path, opts, mapper.getTypeFactory().constructType(typeRef));
  }

  /** 응답 본문을 버리는 요청(204/DELETE 등). */
  void request(String method, String path, RequestOptions opts) {
    requestInternal(method, path, opts, null);
  }

  /** TS page() 미러: 배열이면 next_cursor=null 페이지로 감싸고, 객체면 그대로 역직렬화. */
  <T> Page<T> requestPage(String method, String path, RequestOptions opts, Class<T> elementType) {
    Raw raw = execute(method, path, opts);
    JavaType listType =
        mapper.getTypeFactory().constructCollectionType(List.class, elementType);
    if (raw.body == null || raw.body.isBlank()) {
      return new Page<>(new ArrayList<>(), null);
    }
    try {
      String trimmed = raw.body.stripLeading();
      if (trimmed.startsWith("[")) {
        List<T> arr = mapper.readValue(raw.body, listType);
        return new Page<>(arr, null);
      }
      JavaType pageType =
          mapper.getTypeFactory().constructParametricType(Page.class, elementType);
      Page<T> p = mapper.readValue(raw.body, pageType);
      List<T> data = p.data() != null ? p.data() : new ArrayList<>();
      return new Page<>(data, p.nextCursor());
    } catch (Exception e) {
      throw new LoftBoxException("응답 파싱 실패: " + e.getMessage(), e);
    }
  }

  private <T> T requestInternal(String method, String path, RequestOptions opts, JavaType type) {
    Raw raw = execute(method, path, opts);
    if (type == null || raw.body == null || raw.body.isBlank()) {
      return null;
    }
    try {
      return mapper.readValue(raw.body, type);
    } catch (Exception e) {
      throw new LoftBoxException("응답 파싱 실패: " + e.getMessage(), e);
    }
  }

  /** HTTP 를 실행하고 에러를 매핑한다. 성공 시 raw 본문 문자열을 반환한다. */
  private Raw execute(String method, String path, RequestOptions opts) {
    RequestOptions o = opts != null ? opts : RequestOptions.empty();
    URI uri = URI.create(baseUrl + path + buildQuery(o.query));

    HttpRequest.Builder rb =
        HttpRequest.newBuilder(uri)
            .timeout(timeout)
            .header("Authorization", "Bearer " + apiKey)
            .header("Accept", "application/json")
            .header("User-Agent", USER_AGENT);

    HttpRequest.BodyPublisher publisher;
    if (o.json != null) {
      String json;
      try {
        json = mapper.writeValueAsString(o.json);
      } catch (Exception e) {
        throw new LoftBoxException("요청 직렬화 실패: " + e.getMessage(), e);
      }
      publisher = HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
      rb.header("Content-Type", "application/json");
    } else {
      publisher = HttpRequest.BodyPublishers.noBody();
    }
    rb.method(method, publisher);

    if (o.headers != null) {
      for (Map.Entry<String, String> h : o.headers.entrySet()) {
        rb.header(h.getKey(), h.getValue());
      }
    }

    HttpResponse<String> resp;
    try {
      resp = httpClient.send(rb.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    } catch (Exception e) {
      throw new LoftBoxException("요청 실패: " + e.getMessage(), e);
    }

    String requestId = resp.headers().firstValue("x-request-id").orElse(null);
    String text = resp.body();
    int status = resp.statusCode();

    if (status < 200 || status >= 300) {
      throw buildError(status, text, requestId, resp.headers().firstValue("retry-after").orElse(null));
    }
    return new Raw(text, requestId);
  }

  /** 에러 본문 파싱은 TS SDK 와 동일: {@code {"error":{message,retry_after}}} 우선 + Retry-After 헤더. */
  private LoftBoxException buildError(int status, String text, String requestId, String headerRa) {
    Object body = parseLoose(text);
    String message = "HTTP " + status;
    Integer retryAfterSecs = null;

    if (body instanceof Map<?, ?> m) {
      Object err = m.get("error");
      if (err instanceof Map<?, ?> eo) {
        Object msg = eo.get("message");
        if (msg instanceof String s) {
          message = s;
        }
        Object ra = eo.get("retry_after");
        if (ra instanceof Number n) {
          retryAfterSecs = n.intValue();
        }
      } else if (m.get("message") instanceof String s) {
        message = s;
      } else if (err instanceof String s) {
        message = s;
      } else if (m.get("detail") instanceof String s) {
        message = s;
      }
    } else if (body instanceof String s && !s.isEmpty()) {
      message = s;
    }

    if (headerRa != null && headerRa.matches("\\d+")) {
      retryAfterSecs = Integer.parseInt(headerRa);
    }

    return ErrorFactory.forStatus(status, message, body, requestId, retryAfterSecs);
  }

  /** 본문을 JSON 으로 파싱 시도하고, 실패하면 raw string 으로 둔다(TS 미러). */
  private Object parseLoose(String text) {
    if (text == null || text.isEmpty()) {
      return null;
    }
    try {
      return mapper.readValue(text, new TypeReference<Object>() {});
    } catch (Exception e) {
      return text;
    }
  }

  private static String buildQuery(Map<String, Object> query) {
    if (query == null || query.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<String, Object> e : query.entrySet()) {
      Object v = e.getValue();
      if (v == null) {
        continue;
      }
      String sv = String.valueOf(v);
      if (sv.isEmpty()) {
        continue;
      }
      sb.append(sb.length() == 0 ? "?" : "&");
      sb.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8));
      sb.append("=");
      sb.append(URLEncoder.encode(sv, StandardCharsets.UTF_8));
    }
    return sb.toString();
  }

  static String pathEscape(String segment) {
    // 경로 세그먼트 인코딩: URLEncoder 는 공백을 +, 슬래시를 그대로 두므로 보정.
    return URLEncoder.encode(segment, StandardCharsets.UTF_8)
        .replace("+", "%20")
        .replace("%2F", "%2F");
  }

  private static String stripTrailingSlash(String s) {
    return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
  }

  private record Raw(String body, String requestId) {}

  /** 단일 요청의 바디/쿼리/헤더. */
  static final class RequestOptions {
    Object json;
    Map<String, Object> query;
    Map<String, String> headers;

    static RequestOptions empty() {
      return new RequestOptions();
    }

    RequestOptions json(Object json) {
      this.json = json;
      return this;
    }

    RequestOptions query(Map<String, Object> query) {
      this.query = query;
      return this;
    }

    RequestOptions header(String key, String value) {
      if (this.headers == null) {
        this.headers = new LinkedHashMap<>();
      }
      this.headers.put(key, value);
      return this;
    }
  }

  /** {@link LoftBoxClient} 빌더. apiKey 필수. */
  public static final class Builder {
    private String apiKey;
    private String baseUrl;
    private Duration timeout;
    private HttpClient httpClient;

    /** API 키(필수). */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /** base URL(기본 https://api.loftbox.net). */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /** 요청 타임아웃(기본 30s). */
    public Builder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
    }

    /** 커스텀 HttpClient 주입(프록시/테스트용). 주입 시 connectTimeout 은 그 클라이언트를 따른다. */
    public Builder httpClient(HttpClient httpClient) {
      this.httpClient = httpClient;
      return this;
    }

    public LoftBoxClient build() {
      return new LoftBoxClient(this);
    }
  }
}
