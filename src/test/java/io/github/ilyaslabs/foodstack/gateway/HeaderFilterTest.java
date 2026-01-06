package io.github.ilyaslabs.foodstack.gateway;

import io.github.ilyaslabs.foodstack.security.guard.SecurityHeaders;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.model.NottableString.not;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

/**
 *
 * @author Muhammad Ilyas (m.ilyas@live.com)
 */
@SpringBootTest
@ActiveProfiles("test-header-filter")
@AutoConfigureWebTestClient
@Import({TestContainersMockServerConfiguration.class})
class HeaderFilterTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    protected MockServerClient mockServerClient;

    /**
     * Tests API gateway header on unauthorized request
     */
    @Test
    void testAPIGatewayHeaderIsSetFonUnauthorizedRequest() {

        mockServerClient.when(request().withPath("/api/v1/authenticate").withMethod("GET"))
                .respond(response()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("ok response")
                );

        webTestClient.get()
                .uri("/test-service/api/v1/authenticate")
                .exchange()
                .expectStatus().isOk();

        // verify that the API gateway header is set on an unauthorized request
        mockServerClient.verify(request().withPath("/api/v1/authenticate").withMethod("GET")
                .withHeader(SecurityHeaders.X_API_GATEWAY.getName(), "true")
        );

    }

    /**
     * Test all secured headers are removed from request if contains any
     */
    @Test
    void testAllSecuredHeadersAreRemovedFromRequest() {

        mockServerClient.when(request().withPath("/api/v1/authenticate").withMethod("GET"))
                .respond(response()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("ok response")
                );

        webTestClient.get()
                .uri("/test-service/api/v1/authenticate")
                .headers((headers) -> {
                    headers.add(SecurityHeaders.X_SCOPES.getName(), "read");
                    headers.add(SecurityHeaders.X_USER_ID.getName(), "1234567890");
                })
                .exchange()
                .expectStatus().isOk();

        // verify that all secured headers are removed from the request
        mockServerClient.verify(request().withPath("/api/v1/authenticate").withMethod("GET")
                .withHeader(SecurityHeaders.X_API_GATEWAY.getName(), "true")
                .withHeader(not(SecurityHeaders.X_SCOPES.getName()))
                .withHeader(not(SecurityHeaders.X_USER_ID.getName()))
        );
    }

    /**
     * Test security headers are populated with correct values when authenticated with jwt token
     */
    @Test
    void testSecurityHeadersArePopulatedWithCorrectValuesWhenAuthenticatedWithJwtToken() {

        mockServerClient.when(request().withPath("/api/v1/test").withMethod("GET"))
                .respond(response()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("ok response")
                );

        webTestClient
                .mutateWith(
                        mockJwt()
                                .jwt((jwt) ->
                                        jwt
                                                .claim("scope", "READ WRITE")
                                                .subject("test-subject")

                                )
                )
                .get()
                .uri("/test-service/api/v1/test")
                .exchange()
                .expectStatus().isOk();

        // verify that headers are populated with correct values
        mockServerClient.verify(request().withPath("/api/v1/test").withMethod("GET")
                .withHeader(SecurityHeaders.X_API_GATEWAY.getName(), "true")
                .withHeader(SecurityHeaders.X_SCOPES.getName(), "READ WRITE")
                .withHeader(SecurityHeaders.X_USER_ID.getName(), "test-subject")
        );
    }

}