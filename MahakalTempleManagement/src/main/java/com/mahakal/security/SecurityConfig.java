package com.mahakal.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.mahakal.internal.InternalApiKeyFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final CustomUserDetailsService userDetailsService;
	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final PasswordEncoder passwordEncoder;
	private final InternalApiKeyFilter internalApiKeyFilter;

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.cors(cors -> cors.configurationSource(corsConfigurationSource())).csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/users/register", "/api/users/login", "/api/users/forgot-password",
								"/api/users/reset-password").permitAll()
						.requestMatchers("/api/metadata/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/*").hasAnyRole("ADMIN", "SUPER_ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/*/user/*").hasAnyRole("ADMIN", "SUPER_ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/api/*/*/status").hasAnyRole("ADMIN", "SUPER_ADMIN")
						.requestMatchers(HttpMethod.GET, "/api/*/search").hasAnyRole("ADMIN", "SUPER_ADMIN")
						.requestMatchers("/api/dashboard/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
						
						.requestMatchers(HttpMethod.GET, "/api/users/pending").hasRole("SUPER_ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/users/*/approve").hasRole("SUPER_ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/users/*/reject").hasRole("SUPER_ADMIN")
						.requestMatchers("/internal/**").permitAll()   // protected by InternalApiKeyFilter instead, not JWT
						.anyRequest()
						.authenticated())
				.authenticationProvider(authenticationProvider())
				.addFilterBefore(internalApiKeyFilter, UsernamePasswordAuthenticationFilter.class)
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of("http://localhost:5173"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}