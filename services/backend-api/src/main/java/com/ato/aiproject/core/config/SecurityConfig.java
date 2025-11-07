package com.ato.aiproject.core.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value; // 1. @Value import
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer; // 2. WebMvcConfigurer import

import java.nio.file.Paths; // 3. Paths import

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig implements WebMvcConfigurer { // 4. WebMvcConfigurer 구현

    // --- 정적 리소스(이미지) 매핑 ---

    // 5. application.yml의 값을 주입받음
    @Value("${ai.project.root}")
    private String aiProjectRoot;

    /**
     * WebMvcConfigurer 구현: 정적 리소스(이미지) 경로를 매핑합니다.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // React가 요청할 URL 패턴
        String resourcePath = "/ai/models/plots/**";

        // 6. 주입받은 aiProjectRoot 값과 "ai/models/plots"를 조합
        String fileLocation = "file:" + Paths.get(aiProjectRoot, "ai/models/plots").toAbsolutePath().toString() + "/";

        // (디버깅용) 콘솔에 실제 매핑 경로 출력
        System.out.println("=========================================================");
        System.out.println("Resource Path (URL): " + resourcePath);
        System.out.println("File Location (Disk): " + fileLocation);
        System.out.println("=========================================================");

        registry.addResourceHandler(resourcePath)
                .addResourceLocations(fileLocation);
    }
    // --- [ 설정 끝 ] ---


    // --- SecurityConfig 보안 설정 ---
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())

            // 7. .cors() 설정 제거 (CorsConfig가 처리)

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/users/**").permitAll()
                .requestMatchers("/api/admin/**").permitAll()
                .requestMatchers("/ai/models/plots/**").permitAll() // 이미지 경로 허용

                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}