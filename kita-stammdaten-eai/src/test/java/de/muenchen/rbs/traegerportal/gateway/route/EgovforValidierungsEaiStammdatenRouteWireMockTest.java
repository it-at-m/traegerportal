/*
 * The MIT License
 * Copyright © 2026 Landeshauptstadt München | it@M
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package de.muenchen.rbs.traegerportal.gateway.route;

import static de.muenchen.rbs.traegerportal.gateway.TestConstants.SPRING_TEST_PROFILE;

import de.muenchen.rbs.traegerportal.gateway.OAuthSecurityMockConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({ SPRING_TEST_PROFILE })
@EnableWireMock(
    @ConfigureWireMock(
            filesUnderDirectory = "src/test/resources/mappings/EgovforValidierungsEaiStammdatenRouteWireMockTest"
    )
)
@Import({ OAuthSecurityMockConfiguration.class })
class EgovforValidierungsEaiStammdatenRouteWireMockTest {

    public static final String PATH_SEARCH_TRAEGER = "/clients/egovfor-validierungs-eai/search/traeger";
    public static final String PATH_SEARCH_EINRICHTUNGEN_FOR_TRAEGER = "/clients/egovfor-validierungs-eai/search/einrichtungen";
    public static final String PATH_SEARCH_ANSPRECHPARTNER_FOR_TRAEGER = "/clients/egovfor-validierungs-eai/search/traegeransprechpartner";
    public static final String QUERY_PARAM_UNTERNEHMENSKONTO_ID = "unternehmenskontoId";
    public static final String QUERY_PARAM_ID = "id";
    public static final String UNTERNEHMENSKONTO_ID = "7f3b2a91-8c4d-4e62-a5b7-19d6f0c83e24";

    @Autowired
    private OAuthSecurityMockConfiguration oauthSecurityMockConfiguration;
    @Autowired
    private WebTestClient webTestClient;

    @Test
    void search_traeger_get_success() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.OK)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(1337);
    }

    @Test
    void search_traeger_get_query_param_missing() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_TRAEGER)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void stammdaten_traeger_get_forbidden() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .build())
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void stammdaten_einrichtung_for_traeger_get_success() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_EINRICHTUNGEN_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .queryParam(QUERY_PARAM_ID, 1337)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.OK)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(1337);
    }

    @Test
    void stammdaten_einrichtung_for_traeger_get_forbidden() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_EINRICHTUNGEN_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .queryParam(QUERY_PARAM_ID, 1337)
                        .build())
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void stammdaten_einrichtung_for_traeger_get_query_param_missing() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_EINRICHTUNGEN_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_ID, 1337)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void stammdaten_ansprechpartner_for_traeger_get_success() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_ANSPRECHPARTNER_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .queryParam(QUERY_PARAM_ID, 456_489)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.OK)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(456_489);
    }

    @Test
    void stammdaten_ansprechpartner_for_traeger_get_forbidden() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_ANSPRECHPARTNER_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_UNTERNEHMENSKONTO_ID, UNTERNEHMENSKONTO_ID)
                        .queryParam(QUERY_PARAM_ID, 456_489)
                        .build())
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void stammdaten_ansprechpartner_for_traeger_get_query_param_missing() {
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH_SEARCH_ANSPRECHPARTNER_FOR_TRAEGER)
                        .queryParam(QUERY_PARAM_ID, 456_489)
                        .build())
                .headers(oauthSecurityMockConfiguration::addFrontendBearerAuth)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
