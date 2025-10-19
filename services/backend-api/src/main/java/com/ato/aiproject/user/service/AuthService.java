package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.AuthCode;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.repository.AuthCodeRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.SignupRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final AuthCodeRepository authCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    
    @Transactional
    public void signup(SignupRequestDto dto) {
        // 1. 중복 체크
        if (userRepository.existsByLoginId(dto.getLoginId())) {
            throw new RuntimeException("이미 존재하는 아이디입니다");
        }
        
        // 2. 비밀번호 암호화
        String passwordHash = passwordEncoder.encode(dto.getPassword());
        
        // 3. 사용자 생성
        User user = User.builder()
                .loginId(dto.getLoginId())
                .passwordHash(passwordHash)
                .passwordAlgo("BCrypt")
                .isVerified(false)
                .nickname(dto.getNickname())
                .birthDate(dto.getBirthDate() != null ? LocalDate.parse(dto.getBirthDate()) : null)
                .sex(dto.getSex())
                .balanceMileage(0)
                .role(1)
                .build();
        
        userRepository.save(user);
        
        // 4. 인증 코드 생성 및 이메일 발송
        sendVerificationEmail(user, dto.getEmail());
    }
    
    @Transactional
    public void sendVerificationEmail(User user, String email) {
        // 1. 6자리 랜덤 인증 코드 생성
        Random random = new Random();
        long code = 100000 + random.nextInt(900000); // 100000 ~ 999999
        
        // 2. 코드 해시화 및 저장
        String codeHash = String.valueOf(code); // 실제로는 해시화 필요
        
        AuthCode authCode = AuthCode.builder()
                .user(user)
                .codeHash(codeHash)
                .expiredAt(LocalDateTime.now().plusMinutes(10)) // 10분 유효
                .build();
        
        authCodeRepository.save(authCode);
        
        // 3. 이메일 발송
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("forget0329@naver.com");
        message.setTo(email);
        message.setSubject("회원가입 이메일 인증");
        message.setText("회원가입 인증 코드: " + code + "\n\n이 코드는 10분간 유효합니다.");
        
        mailSender.send(message);
    }
    
    @Transactional
    public void verifyEmail(String loginId, Long code) {
        // 1. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 2. 인증 코드 확인
        String codeHash = String.valueOf(code);
        AuthCode authCode = authCodeRepository
                .findByUserAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
                        user, codeHash, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("유효하지 않은 인증 코드입니다"));
        
        // 3. 인증 처리
        authCode.setVerifiedAt(LocalDateTime.now());
        user.setIsVerified(true);
        
        authCodeRepository.save(authCode);
        userRepository.save(user);
    }
}
