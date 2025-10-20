package com.ato.aiproject.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 비밀번호 해시 생성 유틸리티
 * 관리자 계정 생성 시 비밀번호를 BCrypt로 암호화하기 위한 도구
 */
public class PasswordHashGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 테스트용 관리자 비밀번호
        String password = "AdminPassword123!";
        String hash = encoder.encode(password);
        
        System.out.println("=================================");
        System.out.println("비밀번호 해시 생성기");
        System.out.println("=================================");
        System.out.println("원본 비밀번호: " + password);
        System.out.println("암호화된 해시: " + hash);
        System.out.println("=================================");
        System.out.println();
        System.out.println("SQL 삽입 예시:");
        System.out.println("INSERT INTO `admins` (`login_id`, `password_hash`, `password_algo`, `admin_name`, `role`, `created_at`, `updated_at`)");
        System.out.println("VALUES ('admin_kim', '" + hash + "', 'BCrypt', '이준우', 1, NOW(), NOW());");
        System.out.println();
    }
}

