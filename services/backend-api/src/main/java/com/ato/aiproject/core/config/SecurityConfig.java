package com.ato.aiproject.core.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig implements WebMvcConfigurer { // WebMvcConfigurer 구현

    // --- 정적 리소스(이미지) 매핑을 위해 ---
    @Value("${ai.project.root}")
    private String aiProjectRoot;

    /**
     * WebMvcConfigurer 구현: 정적 리소스(이미지) 경로를 매핑합니다.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // React가 요청할 URL 패턴
        String resourcePath = "/ai/models/plots/**";

        // 서버 디스크의 실제 파일 경로
        String fileLocation = "file:" + Paths.get(aiProjectRoot, "ai/models/plots").toAbsolutePath().toString() + "/";

        registry.addResourceHandler(resourcePath)
                .addResourceLocations(fileLocation);
    }
    // --- [추가 끝] ---


    // --- SecurityConfig 보안 설정 ---
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            // 1. CORS 설정 적용 (필수)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // --- [ ⬇️ 403 오류 해결을 위한 핵심 코드 ⬇️ ] ---
                // 2. /api/admin/ 하위의 "모든" 경로(/**)를 허용합니다.
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/users/**").permitAll()
                .requestMatchers("/api/admin/**").permitAll() // ⬅️ "운동"과 "ai-models"가 모두 포함됨

                // 3. Plot 이미지 경로 권한 추가 (필수)
                .requestMatchers("/ai/models/plots/**").permitAll()
                // --- [ ⬆️ 403 오류 해결을 위한 핵심 코드 ⬆️ ] ---

                .anyRequest().authenticated()
            );

        return http.build();
    }

    // 4. CORS 설정 Bean (필수)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // React 앱 주소 (예: 3000번 포트)
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://127.0.0.1:3000"));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 모든 경로에 적용
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}