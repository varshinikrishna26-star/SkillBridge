package com.skillbridge.config;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.skillbridge.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

private final JwtAuthenticationFilter jwtAuthenticationFilter;

public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

// GLOBAL CORS CONFIGURATION
@Bean
public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(
            List.of("http://localhost:5173"));

    configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

    configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type"));

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {

    http
        .csrf(csrf -> csrf.disable())

        .cors(cors ->
                cors.configurationSource(corsConfigurationSource()))

        .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

        .authorizeHttpRequests(auth -> auth

            // OPTIONS REQUESTS
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            // PUBLIC APIs
            .requestMatchers(
                    HttpMethod.POST,
                    "/api/users/register",
                    "/api/auth/login"
            ).permitAll()

            // PUBLIC HOMEPAGE - VIEW ALL COURSES
            .requestMatchers(
                    HttpMethod.GET,
                    "/api/courses"
            ).permitAll()

            // DASHBOARD AUTHORIZATION
            .requestMatchers("/api/dashboard/student")
                    .hasRole("STUDENT")

            .requestMatchers("/api/dashboard/mentor")
                    .hasRole("MENTOR")

            .requestMatchers("/api/dashboard/admin")
                    .hasRole("ADMIN")

            // ADMIN - VIEW ALL USERS
            .requestMatchers(
                    HttpMethod.GET,
                    "/api/users/admin/all"
            ).hasRole("ADMIN")

            // ADMIN - CREATE COURSE
            .requestMatchers(
                    HttpMethod.POST,
                    "/api/courses/admin"
            ).hasRole("ADMIN")

            // ADMIN - UPDATE ANY COURSE
            .requestMatchers(
                    HttpMethod.PUT,
                    "/api/courses/admin/**"
            ).hasRole("ADMIN")

            // MENTOR - CREATE COURSE
            .requestMatchers(
                    HttpMethod.POST,
                    "/api/courses"
            ).hasAnyRole("MENTOR", "ADMIN")

            // MENTOR / ADMIN - UPDATE COURSE
            .requestMatchers(
                    HttpMethod.PUT,
                    "/api/courses/**"
            ).hasAnyRole("MENTOR", "ADMIN")

            // MENTOR / ADMIN - DELETE COURSE
            .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/courses/**"
            ).hasAnyRole("MENTOR", "ADMIN")

            // OTHER COURSE APIs REQUIRE LOGIN
            .requestMatchers(
                    HttpMethod.GET,
                    "/api/courses/**"
            ).authenticated()

            // ENROLLMENT AUTHORIZATION
            .requestMatchers("/api/enrollments/**")
                    .hasRole("STUDENT")

            // LESSON AUTHORIZATION
            .requestMatchers(HttpMethod.POST, "/api/lessons/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.PUT, "/api/lessons/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.DELETE, "/api/lessons/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.GET, "/api/lessons/**")
                    .authenticated()

            // PROGRESS AUTHORIZATION
            .requestMatchers("/api/progress/**")
                    .hasRole("STUDENT")

            // REVIEW AUTHORIZATION
            .requestMatchers(HttpMethod.POST, "/api/reviews/**")
                    .hasRole("STUDENT")

            .requestMatchers(HttpMethod.PUT, "/api/reviews/**")
                    .hasRole("STUDENT")

            .requestMatchers(HttpMethod.DELETE, "/api/reviews/**")
                    .hasRole("STUDENT")

            .requestMatchers(HttpMethod.GET, "/api/reviews/**")
                    .authenticated()

            // QUIZ AUTHORIZATION
            .requestMatchers(HttpMethod.POST, "/api/quizzes/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.PUT, "/api/quizzes/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.DELETE, "/api/quizzes/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            .requestMatchers(HttpMethod.GET, "/api/quizzes/**")
                    .authenticated()

            // QUIZ QUESTION AUTHORIZATION
            .requestMatchers(
                    HttpMethod.GET,
                    "/api/quiz-questions/student/**"
            ).hasRole("STUDENT")

            .requestMatchers("/api/quiz-questions/**")
                    .hasAnyRole("MENTOR", "ADMIN")

            // QUIZ ATTEMPT AUTHORIZATION
            .requestMatchers(
                    HttpMethod.POST,
                    "/api/quiz-attempts/submit"
            ).hasRole("STUDENT")

            .requestMatchers(
                    HttpMethod.GET,
                    "/api/quiz-attempts/**"
            ).hasRole("STUDENT")

            // ALL OTHER APIs
            .anyRequest().authenticated()
        )

        // ACCESS DENIED HANDLING
        .exceptionHandling(exception ->
                exception.accessDeniedHandler(
                        (request, response, accessDeniedException) -> {

                            accessDeniedException.printStackTrace();

                            response.sendError(
                                    HttpServletResponse.SC_FORBIDDEN,
                                    accessDeniedException.getMessage()
                            );
                        }
                )
        )

        .formLogin(form -> form.disable())

        .httpBasic(basic -> basic.disable())

        .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
        );

    return http.build();
}

}