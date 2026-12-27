
package com.resolvehub.security.config;

import jakarta.servlet.DispatcherType;

import com.resolvehub.security.handler.SecurityErrorHandler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;

import com.resolvehub.security.jwt.ResolveHubJwtAuthenticationConverter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(
	        HttpSecurity http,
	        ResolveHubJwtAuthenticationConverter jwtConverter,
	        SecurityErrorHandler securityErrorHandler)
	        throws Exception {

        http

            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .logout(AbstractHttpConfigurer::disable)

            .requestCache(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .authorizeHttpRequests(auth -> auth

                    .dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll()

                    .requestMatchers(
                            HttpMethod.GET,
                            "/actuator/health",
                            "/actuator/health/liveness",
                            "/actuator/health/readiness"
                    ).permitAll()

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/auth/login"
                    ).permitAll()

                    .anyRequest().authenticated()
            )

            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(securityErrorHandler)
                    .accessDeniedHandler(securityErrorHandler)
            )

            .oauth2ResourceServer(oauth2 -> oauth2
                    .authenticationEntryPoint(securityErrorHandler)
                    .accessDeniedHandler(securityErrorHandler)
                    .jwt(jwt -> jwt
                            .jwtAuthenticationConverter(jwtConverter)
                    )
            );

        return http.build();
    }
}
