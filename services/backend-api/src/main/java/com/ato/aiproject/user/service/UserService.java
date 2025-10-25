package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.UpdateUserInfoResponseDto;
import com.ato.aiproject.user.dto.UserInfoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 비밀번호 변경
     * @param token JWT 토큰
     * @param currentPassword 현재 비밀번호
     * @param newPassword 새 비밀번호
     */
    @Transactional
    public void changePassword(String token, String currentPassword, String newPassword) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId;
        try {
            loginId = jwtUtil.getLoginIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 현재 비밀번호 확인
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new RuntimeException("현재 비밀번호가 일치하지 않습니다");
        }
        
        // 4. 새 비밀번호로 변경
        String newPasswordHash = passwordEncoder.encode(newPassword);
        user.setPasswordHash(newPasswordHash);
        
        userRepository.save(user);
    }
    
    /**
     * 회원 탈퇴
     * @param token JWT 토큰
     */
    @Transactional
    public void deleteAccount(String token) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId;
        try {
            loginId = jwtUtil.getLoginIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 사용자 삭제 (연관된 데이터는 ON DELETE CASCADE로 자동 삭제됨)
        userRepository.delete(user);
    }
    
    /**
     * 회원 정보 수정
     * @param token JWT 토큰
     * @param nickname 변경할 닉네임 (Optional)
     * @param birthDate 변경할 생년월일 (Optional)
     * @param sex 변경할 성별 (Optional)
     * @return 수정된 사용자 정보
     */
    @Transactional
    public UpdateUserInfoResponseDto updateUserInfo(String token, String nickname, String birthDate, Integer sex) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId;
        try {
            loginId = jwtUtil.getLoginIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 닉네임 수정 (Optional)
        if (nickname != null && !nickname.trim().isEmpty()) {
            user.setNickname(nickname);
        }
        
        // 4. 생년월일 수정 (Optional)
        if (birthDate != null && !birthDate.trim().isEmpty()) {
            try {
                LocalDate parsedDate = LocalDate.parse(birthDate, DateTimeFormatter.ISO_DATE);
                user.setBirthDate(parsedDate);
            } catch (Exception e) {
                throw new RuntimeException("잘못된 날짜 형식입니다. YYYY-MM-DD 형식으로 입력해주세요.");
            }
        }
        
        // 5. 성별 수정 (Optional)
        if (sex != null) {
            if (sex != 0 && sex != 1) {
                throw new RuntimeException("성별은 0(여성) 또는 1(남성)이어야 합니다");
            }
            user.setSex(sex);
        }
        
        // 6. 변경사항 저장
        userRepository.save(user);
        
        // 7. 응답 DTO 생성
        return UpdateUserInfoResponseDto.builder()
                .id(user.getId())
                .login_id(user.getLoginId())
                .nickname(user.getNickname())
                .birth_date(user.getBirthDate() != null ? user.getBirthDate().toString() : null)
                .sex(user.getSex())
                .balance_mileage(user.getBalanceMileage())
                .build();
    }
    
    /**
     * 내 정보 조회
     * @param token JWT 토큰
     * @return 사용자 정보
     */
    @Transactional(readOnly = true)
    public UserInfoResponseDto getUserInfo(String token) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId;
        try {
            loginId = jwtUtil.getLoginIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 응답 DTO 생성
        return UserInfoResponseDto.builder()
                .id(user.getId())
                .login_id(user.getLoginId())
                .nickname(user.getNickname())
                .birth_date(user.getBirthDate() != null ? user.getBirthDate().toString() : null)
                .email(user.getEmail())
                .sex(user.getSex())
                .balance_mileage(user.getBalanceMileage())
                .created_at(user.getCreatedAt().format(DATE_TIME_FORMATTER))
                .build();
    }
}
