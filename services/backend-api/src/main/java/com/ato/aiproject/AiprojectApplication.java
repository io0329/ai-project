package com.ato.aiproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync; // @EnableAsync 임포트

@SpringBootApplication // Spring Boot 앱임을 명시
@EnableAsync // @Async 기능을 활성화
public class AiprojectApplication { // 파일 이름과 클래스 이름 일치

    public static void main(String[] args) {
        SpringApplication.run(AiprojectApplication.class, args); // 애플리케이션 실행
    }

}