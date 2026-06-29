package io.hd_backend.blogtest.common.config;

import io.hd_backend.blogtest.common.security.JwtAuthenticationFilter;
import io.hd_backend.blogtest.common.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(HttpMethod.GET, EndPoints.GET_PUBLIC).permitAll()
                                .requestMatchers(HttpMethod.POST, EndPoints.POST_PUBLIC).permitAll()

                                .requestMatchers(HttpMethod.GET, EndPoints.GET_AUTHENTICATED).authenticated()

                                .requestMatchers(HttpMethod.PUT, EndPoints.PUT_AUTHENTICATED).authenticated()

                                .requestMatchers(HttpMethod.POST, EndPoints.POST_AUTHENTICATED).authenticated()

                                .requestMatchers(HttpMethod.DELETE, EndPoints.DELETE_AUTHENTICATED).authenticated()

                                .anyRequest().denyAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    static public class EndPoints {

        public static final String[] GET_PUBLIC = {
                "/",
                "/posts",
                "/posts/**",
                "/login",
                "/register",
                "/css/**",
                "/js/**",
                "/images/**",
                "/favicon.ico",
                "/api/posts",
                "/api/posts/*",
                "/api/posts/*/comments"
        };

        public static final String[] GET_AUTHENTICATED = {
                "/api/users/me"
        };

        public static final String[] POST_PUBLIC = {
                "/api/users/refresh",
                "/api/users/login",
                "/api/users/signup"
        };

        public static final String[] POST_AUTHENTICATED = {
                "/api/users/logout",
                "/api/posts",
                "/api/posts/*/comments"
        };
        public static final String[] PUT_AUTHENTICATED = {
                "/api/users/**",
                "/api/posts/**"
        };

        public static final String[] DELETE_AUTHENTICATED = {
                "/api/users/**",
                "/api/posts/**",
                "/api/posts/*/comments/*"
        };

    }
}
