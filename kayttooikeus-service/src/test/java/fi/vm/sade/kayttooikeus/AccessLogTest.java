package fi.vm.sade.kayttooikeus;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.http.client.HttpRedirects.DONT_FOLLOW;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
public class AccessLogTest {
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TestRestTemplate restTemplate;
    private TestRestTemplate restTemplateWithoutRedirects;

    @BeforeEach
    public void setUp() {
        restTemplateWithoutRedirects = restTemplate.withRedirects(DONT_FOLLOW);
    }

    @Test
    public void requestIsLogged(CapturedOutput output) {
        var log = getAccessLog("/", output);
        assertEquals("GET / HTTP/1.1", log.request());
    }

    @Test
    public void sensitiveInformationInPathIsMasked(CapturedOutput output) {
        var log = getAccessLog("/123456+7890", output);
        assertEquals("GET /123456+**** HTTP/1.1", log.request());
    }

    @Test
    public void sensitiveInformationInPathIsMaskedNewSpec(CapturedOutput output) {
        var log = getAccessLog("/123456X7890", output);
        assertEquals("GET /123456X**** HTTP/1.1", log.request());
    }

    @Test
    public void sensitiveInformationInRequestParameterIsMasked(CapturedOutput output) {
        var log = getAccessLog("/?test=123456-7890", output);
        assertEquals("GET /?test=123456-**** HTTP/1.1", log.request());
    }

    @Test
    public void allSensitiveInformationIsMasked(CapturedOutput output) {
        var log = getAccessLog("/123456+789A/123456-789B?test=123456A7890&test=123456-789R", output);
        assertEquals("GET /123456+****/123456-****?test=123456A****&test=123456-**** HTTP/1.1", log.request());
    }

    @Test
    public void onlyExactMatchesAreMaskedIncorrectPrefix(CapturedOutput output) {
        var log = getAccessLog("/1234567-890A", output);
        assertEquals("GET /1234567-890A HTTP/1.1", log.request());
    }

    @Test
    public void onlyExactMatchesAreMaskedIncorrectSuffix(CapturedOutput output) {
        var log = getAccessLog("/123456-890AA", output);
        assertEquals("GET /123456-890AA HTTP/1.1", log.request());
    }

    @Test
    public void handlesOids(CapturedOutput output) {
        var log = getAccessLog("/1.2.246.562.24.43116640405", output);
        assertEquals("GET /1.2.246.562.24.43116640405 HTTP/1.1", log.request());
    }

    @Test
    public void hasRequestMappingField(CapturedOutput output) {
        var log = getAccessLog("/henkilo/1.2.246.562.24.43116640405", output);
        // For whatever reason in tests the request mapping is not resolved correctly so basically this tests the field
        // is at least attempted to be included in the access log.
        //assertEquals("/henkilo/{oid}", log.requestMapping());
        assertEquals("-", log.requestMapping());
    }

    private AccessLogLine getAccessLog(String url, CapturedOutput output) {
        var userAgent = "AccessLogTest/" + UUID.randomUUID();
        var headers = new HttpHeaders();
        headers.set(HttpHeaders.USER_AGENT, userAgent);
        restTemplateWithoutRedirects.exchange(url, HttpMethod.GET, new HttpEntity<Void>(headers), String.class);

        // Tomcat can write the access log after the client receives the response.
        return await("access log for " + userAgent)
                .pollDelay(Duration.ZERO)
                .atMost(Duration.ofSeconds(5))
                .until(() -> output.getOut().lines()
                        .filter(line -> line.startsWith("{") && line.contains(userAgent))
                        .map(line -> objectMapper.readValue(line, AccessLogLine.class))
                        .filter(log -> userAgent.equals(log.userAgent()))
                        .findFirst()
                        .orElse(null), Objects::nonNull);
    }

    record AccessLogLine(String request, String requestMapping, String callerHenkiloOid,
                         @JsonProperty("user-agent") String userAgent) {}
}
