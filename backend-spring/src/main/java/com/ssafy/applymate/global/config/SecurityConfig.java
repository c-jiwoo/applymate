package com.ssafy.applymate.global.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	        return http
	                .csrf(csrf -> csrf.disable())
	                .formLogin(form -> form.disable())
	                .httpBasic(basic -> basic.disable())
	                .authorizeHttpRequests(auth -> auth
	                        .requestMatchers(
	                                "/auth/**",
	                                "/swagger-ui/**",
	                                "/v3/api-docs/**"
	                        ).permitAll()
	                        .anyRequest().authenticated()
	                )
	                .build();
	    }
	 
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}