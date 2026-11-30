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

import io.netty.handler.logging.LogLevel;
import org.springframework.cloud.gateway.config.HttpClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

/**
 * Enables textual HTTP client wiretap logging only when both the {@code local} and {@code wiretap}
 * profiles are active. For local development only: outbound
 * wiretap logs may expose backend bearer tokens in Authorization headers. Do not enable wiretap
 * with production credentials or share the resulting logs.
 *
 * @author felix.haala
 */
@Configuration
@Profile("local & wiretap")
public class WiretapConfiguration {

    /**
     * Configures HTTP client wiretap logging with textual output at DEBUG level.
     *
     * @return the HTTP client customizer
     */
    @Bean
    public HttpClientCustomizer wiretapHttpClientCustomizer() {
        return httpClient -> httpClient.wiretap(
                "reactor.netty.http.client.wiretap",
                LogLevel.DEBUG,
                AdvancedByteBufFormat.TEXTUAL);
    }
}
