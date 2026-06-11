package com.ssafy.applymate.global.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.ssafy.applymate.global.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	        return http
	                .csrf(csrf -> csrf.disable())
	                .formLogin(form -> form.disable())
	                .httpBasic(basic -> basic.disable())
	                .sessionManagement(session ->
		                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
		            )
	                .authorizeHttpRequests(auth -> auth
	                        .requestMatchers(
	                                "/auth/signup",
	                                "/auth/login",
	                                "/auth/reissue",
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
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}