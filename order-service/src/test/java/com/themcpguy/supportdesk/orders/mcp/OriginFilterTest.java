package com.themcpguy.supportdesk.orders.mcp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The Streamable HTTP transport requires a server to validate the Origin header, so that a
 * page open in the browser cannot call the MCP endpoint on localhost.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OriginFilterTest {

    private static final String INITIALIZE = """
            {"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-11-25","capabilities":{},"clientInfo":{"name":"test","version":"1"}}}
            """;

    @LocalServerPort
    int port;

    @Test
    @DisplayName("a browser page from an origin the server does not know gets 403")
    void shouldRejectAForeignOrigin() {
        assertThat(initialize("https://evil.example")).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("the frontend's origin is let through")
    void shouldAcceptTheFrontendOrigin() {
        assertThat(initialize("http://localhost:5173")).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("a request without an Origin header, such as curl or support-agent, is let through")
    void shouldAcceptARequestWithoutAnOrigin() {
        assertThat(initialize(null)).isEqualTo(HttpStatus.OK);
    }

    private HttpStatus initialize(String origin) {
        return RestClient.create("http://localhost:" + port)
                .post()
                .uri("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .headers(headers -> {
                    if (origin != null) {
                        headers.setOrigin(origin);
                    }
                })
                .body(INITIALIZE)
                .exchange((request, response) -> HttpStatus.valueOf(response.getStatusCode().value()));
    }
}
