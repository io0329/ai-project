package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.AdminLoginResponseDto;
import com.ato.aiproject.core.entity.Admin;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAuthService {
    
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    /**
     * 관리자 로그인
     * @param loginId 로그인 아이디
     * @param password 비밀번호
     * @return 로그인 응답 (access_token, admin_name)
     */
    @Transactional(readOnly = true)
    public AdminLoginResponseDto login(String loginId, String password) {
        // 1. 관리자 조회
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("아이디 또는 비밀번호가 일치하지 않습니다"));
        
        // 2. 비밀번호 확인
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new RuntimeException("아이디 또는 비밀번호가 일치하지 않습니다");
        }
        
        // 3. JWT 토큰 생성
        String accessToken = jwtUtil.generateToken(admin.getLoginId(), admin.getName());
        
        // 4. 응답 생성
        return AdminLoginResponseDto.builder()
                .admin_name(admin.getName())
                .access_token(accessToken)
                .build();
    }
    
    /**
     * 관리자 로그아웃 (토큰 유효성 검증)
     * @param token JWT 토큰
     */
    @Transactional(readOnly = true)
    public void logout(String token) {
        // 1. 토큰 유효성 검증
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 토큰에서 로그인 아이디 추출 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 관리자입니다"));
        
        // JWT는 stateless이므로 실제 로그아웃 처리는 클라이언트에서 토큰 삭제
        // 여기서는 토큰이 유효한지만 확인
    }
}
