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
package de.muenchen.rbs.traegerportal.gateway.configuration;

import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.BeanRegistrar;
import org.springframework.beans.factory.BeanRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.session.autoconfigure.SessionProperties;
import org.springframework.boot.session.autoconfigure.SessionTimeout;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;

@Slf4j
@Configuration
@Profile("!no-security")
@RequiredArgsConstructor
@Import(SecurityConfiguration.ClientAccessRulesRegistrar.class)
public class SecurityConfiguration {

    private final SessionTimeout sessionTimeout;

    @Bean
    @Order(1)
    public SecurityWebFilterChain webcomponentsFilterChain(final ServerHttpSecurity http) {
        // TODO: Discuss whether to use the "pub" prefix for publicly exposed endpoints.
        http
                .securityMatcher(ServerWebExchangeMatchers.pathMatchers(
                        "/webcomponents/**"))
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll())
                // CSRF protection is not required for public endpoints serving static web components
                .csrf(ServerHttpSecurity.CsrfSpec::disable);

        log.info("Initialized SecurityWebFilterChain for public webcomponents");
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityWebFilterChain meinTraegerApiFilterChain(
            final ServerHttpSecurity http,
            final ResourceserverProperties resourceserverProperties,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") final String issuerUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") final String jwkSetUri) {

        final List<String> pathMatchers = resourceserverProperties
                .main()
                .securityMatcher()
                .pathMatchers();

        http
                .securityMatcher(ServerWebExchangeMatchers.pathMatchers(
                        pathMatchers.toArray(String[]::new)))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .anyExchange().authenticated())
                // CSRF protection is not required because authentication relies exclusively on bearer tokens explicitly sent by the frontend in the Authorization header, not on cookies
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults()));

        log.info("Initialized SecurityWebFilterChain for MeinTraeger API [pathMatchers={}, issuerUri={}, jwkSetUri={}]", pathMatchers, issuerUri, jwkSetUri);
        return http.build();
    }

    @Bean
    @Order(4)
    public SecurityWebFilterChain actuatorFilterChain(final ServerHttpSecurity http) {
        // TODO: Discuss
        //   "/api/*/actuator/info"
        //   "/actuator/info"
        //   "/actuator/metrics"
        //   "/actuator/sbom"
        //   "/actuator/sbom/application"
        http.securityMatcher(ServerWebExchangeMatchers.pathMatchers(
                "/api/*/actuator/info",
                "/actuator/health",
                "/actuator/health/liveness",
                "/actuator/health/readiness",
                "/actuator/info",
                "/actuator/metrics",
                "/actuator/sbom",
                "/actuator/sbom/application"))
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll())
                // CSRF protection is not required for public read-only monitoring and health endpoints
                .csrf(ServerHttpSecurity.CsrfSpec::disable);

        log.info("Initialized SecurityWebFilterChain for public Actuator endpoints");
        return http.build();
    }

    @Bean
    @Order(5)
    public SecurityWebFilterChain fallbackFilterChain(final ServerHttpSecurity http) {
        http
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().authenticated())
                // CSRF protection is not required because unmatched requests are authenticated exclusively using bearer tokens in the Authorization header, not session cookies.
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults()));

        log.info("Initialized SecurityWebFilterChain for unmatched exchanges");
        return http.build();
    }

    /**
     * Returns the session timeout determined by Spring Boot.
     * <p>
     * Prior to Spring Boot 4, the timeout was resolved explicitly using {@link SessionProperties} with
     * {@link ServerProperties#getServlet()} as a fallback,
     * mirroring the timeout resolution described in the
     * <a href="https://docs.spring.io/spring-boot/reference/web/spring-session.html">Spring
     * Session</a> documentation.
     * <p>
     * Since Spring Boot 4, this resolution is encapsulated by {@link SessionTimeout}. An
     * {@link IllegalStateException} is thrown if no session timeout could be
     * determined.
     *
     * @return the resolved session timeout
     * @throws IllegalStateException if no session timeout could be determined
     */
    protected Duration getSessionTimeout() {
        final Duration timeout = sessionTimeout.getTimeout();
        if (timeout == null) {
            throw new IllegalStateException("Unable to determine the session timeout.");
        }
        return timeout;
    }

    /**
     * Creates a security filter chain for a client-specific access rule.
     *
     * @param http the HTTP security builder
     * @param clientAccessRule the client-specific access rule
     * @param clientJwtDecoder the JWT decoder
     * @return the configured security filter chain
     */
    private static SecurityWebFilterChain createClientFilterChain(
            final ServerHttpSecurity http,
            final ResourceserverProperties.ClientAccessRules clientAccessRule,
            final ReactiveJwtDecoder clientJwtDecoder) {

        final String pathMatchers = clientAccessRule.pathMatchers();
        final String clientId = clientAccessRule.clientId();
        final String issuerUri = clientAccessRule.jwt().issuerUri();
        final String jwkSetUri = clientAccessRule.jwt().jwkSetUri();

        http
                .securityMatcher(ServerWebExchangeMatchers.pathMatchers(pathMatchers))
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange()
                        .access((authentication, _) -> authentication
                                .map(auth -> checkClientAuthorization(
                                        auth, clientId, pathMatchers))))
                // CSRF protection is not required for machine-to-machine communication using explicitly supplied bearer tokens without cookie-based authentication
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtDecoder(clientJwtDecoder)));

        log.info("Initialized client-specific SecurityWebFilterChain [pathMatchers={}, clientId={}, issuerUri={}, jwkSetUri={}]",
                pathMatchers, clientId, issuerUri, jwkSetUri);

        return http.build();
    }

    /**
     * Checks whether the JWT client ID matches the allowed client ID.
     *
     * @param auth the authentication to check
     * @param allowedClientId the allowed client ID
     * @param pathMatchers the path pattern used for logging
     * @return the authorization decision
     */
    private static AuthorizationDecision checkClientAuthorization(
            final Authentication auth,
            final String allowedClientId,
            final String pathMatchers) {
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            final String clientId = jwtAuth.getToken().getClaimAsString("client_id");
            final boolean allowed = allowedClientId.equals(clientId);
            log.debug("Client authorization checked [clientId={}, pathMatchers={}, allowed={}]", clientId, pathMatchers, allowed);
            return new AuthorizationDecision(allowed);
        }
        log.debug("Client authorization denied: Unexpected authentication type [allowedClientId={}, pathMatchers={}]", allowedClientId, pathMatchers);
        return new AuthorizationDecision(false);
    }

    /**
     * Factory for creating JWT decoders for client-specific access rules.
     */
    @FunctionalInterface
    public interface ClientJwtDecoderFactory {

        /**
         * Creates a JWT decoder for the given client access rule.
         *
         * @param rule the client-specific access rule
         * @return the configured JWT decoder
         */
        ReactiveJwtDecoder create(ResourceserverProperties.ClientAccessRules rule);
    }

    /**
     * Provides a factory for JWT decoders with client-specific issuer and JWK set configuration.
     *
     * @return the JWT decoder factory
     */
    @Bean
    public ClientJwtDecoderFactory clientJwtDecoderFactory() {
        return rule -> {
            final NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder
                    .withJwkSetUri(rule.jwt().jwkSetUri())
                    .build();

            decoder.setJwtValidator(
                    JwtValidators.createDefaultWithIssuer(rule.jwt().issuerUri()));

            return decoder;
        };
    }

    /**
     * Registers a separate security filter chain for each configured client access rule.
     */
    static class ClientAccessRulesRegistrar implements BeanRegistrar {

        @Override
        public void register(final @NonNull BeanRegistry registry, final @NonNull Environment env) {

            final var rules = Binder.get(env)
                    .bind("resourceserver.client-access-rules",
                            Bindable.listOf(ResourceserverProperties.ClientAccessRules.class))
                    .orElse(List.of());

            rules.forEach(rule -> {
                registry.registerBean(
                        SecurityWebFilterChain.class,
                        spec -> spec
                                .order(3)
                                .supplier(context -> createClientFilterChain(
                                        context.bean(ServerHttpSecurity.class),
                                        rule,
                                        context.bean(ClientJwtDecoderFactory.class).create(rule))));
            });
        }
    }
}
