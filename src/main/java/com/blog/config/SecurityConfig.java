package com.blog.config;

import com.blog.BlogProjectApplication;
import com.blog.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // 인증 권한설정을 하는 설계도 라고 부트에게 알려줌
@EnableWebSecurity
public class SecurityConfig {

    private final BlogProjectApplication blogProjectApplication;

    private final CustomUserDetailsService customUserDetailsService;

    SecurityConfig(CustomUserDetailsService customUserDetailsService, BlogProjectApplication blogProjectApplication) {
        this.customUserDetailsService = customUserDetailsService;
        this.blogProjectApplication = blogProjectApplication;
    }
	
	/*
	 * 비밀번호 암호화 방식 설정
	 * Bcrypt : 단방향 해시 암호화(복호화 방지)
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	// URL을 통해서 들어오는 모든 요청을 filterChain() Method를
		http
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(auth -> auth
					.requestMatchers(
							"/",
							"/login",
							"/register",
							"/css/**",
							"/js/**",
							"/images/**"
							).permitAll()
					
					.requestMatchers("/student/api/file/**").hasRole("ADMIN")
					
					.requestMatchers("/student/api/list").hasAnyRole("USER", "ADMIN")
					
					.anyRequest().authenticated()
					)
			
			.formLogin(form -> form
					.loginPage("/login")
					.loginProcessingUrl("/login")
					.defaultSuccessUrl("/student/api", true)
					.failureUrl("/login?error=true")
					.usernameParameter("username")
					.passwordParameter("password")
					.permitAll()
					)
			.logout(logout -> logout 
					.logoutUrl("/logout")
					.logoutSuccessUrl("/login?logout=true")
					.invalidateHttpSession(true)
					.deleteCookies("JSESSIONID")
					.permitAll()
					)
			
			.userDetailsService(customUserDetailsService);
		
		return http.build();
	}
}
