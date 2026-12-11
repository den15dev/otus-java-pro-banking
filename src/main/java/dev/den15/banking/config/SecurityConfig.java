package dev.den15.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectMapper objectMapper
    ) {

        BearerTokenAuthenticationEntryPoint defaultEntryPoint =
                new BearerTokenAuthenticationEntryPoint();

        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/auth/login",
                            "/api/v1/auth/register"
                    ).permitAll()

                    .requestMatchers(
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**"
                    ).permitAll()

                    .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> {})

                    .authenticationEntryPoint((request, response, ex) -> {
                        defaultEntryPoint.commence(request, response, ex);

                        response.setContentType(
                                MediaType.APPLICATION_JSON_VALUE
                        );

                        response.setCharacterEncoding("UTF-8");

                        objectMapper.writeValue(
                                response.getOutputStream(),
                                Map.of(
                                        "status", HttpStatus.UNAUTHORIZED.value(),
                                        "error", "Unauthorized",
                                        "message", "Authentication is required",
                                        "path", request.getRequestURI()
                                )
                        );
                    })
            );

        return http.build();
    }
}