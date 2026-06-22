package com.ssafy.applymate.global.config;


import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.ssafy.applymate.global.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	        return http
	                .csrf(csrf -> csrf.disable())
	                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
	                .formLogin(form -> form.disable())
	                .httpBasic(basic -> basic.disable())
	                .sessionManagement(session ->
		                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
		            )
	                .exceptionHandling(exception -> exception
	                        .authenticationEntryPoint((request, response, authException) -> {
	                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	                            response.setContentType("application/json;charset=UTF-8");
	                            response.getWriter().write("{\"code\":\"AUTH_005\",\"message\":\"유효하지 않은 토큰입니다.\"}");
	                        })
	                        .accessDeniedHandler((request, response, accessDeniedException) -> {
	                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
	                            response.setContentType("application/json;charset=UTF-8");
	                            response.getWriter().write("{\"code\":\"AUTH_006\",\"message\":\"접근 권한이 없습니다.\"}");
	                        })
	                )
	                .authorizeHttpRequests(auth -> auth
	                        .requestMatchers(
	                                "/auth/signup",
	                                "/auth/login",
	                                "/auth/reissue",
	                                "/jobs/**",
	                                "/users/check-login-id",
	                                "/users/check-email",
	                                "/swagger-ui/**",
	                                "/swagger-ui.html",
	                                "/v3/api-docs/**"
	                        ).permitAll()
	                        .requestMatchers("/admin/**").hasRole("ADMIN")
	                        .anyRequest().authenticated()
	                )
	                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
	                .build();
	    }
    
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PATCH", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
	 
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}