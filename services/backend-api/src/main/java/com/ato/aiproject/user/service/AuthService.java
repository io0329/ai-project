package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.AuthCode;
import com.ato.aiproject.core.entity.FindIdCode;
import com.ato.aiproject.core.entity.PasswordResetCode;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AuthCodeRepository;
import com.ato.aiproject.core.repository.FindIdCodeRepository;
import com.ato.aiproject.core.repository.PasswordResetCodeRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.FindIdResponseDto;
import com.ato.aiproject.user.dto.LoginResponseDto;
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
    private final FindIdCodeRepository findIdCodeRepository;
    private final PasswordResetCodeRepository passwordResetCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final JwtUtil jwtUtil;
    
    /**
     * 아이디 중복 체크
     * @param loginId 체크할 아이디
     * @return true: 사용 가능, false: 이미 사용중
     */
    public boolean checkIdAvailable(String loginId) {
        return !userRepository.existsByLoginId(loginId);
    }
    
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
                .email(dto.getEmail())  // 이메일 저장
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
    
    /**
     * 로그인
     * @param loginId 로그인 아이디
     * @param password 비밀번호
     * @return 로그인 응답 (access_token, nickname)
     */
    public LoginResponseDto login(String loginId, String password) {
        // 1. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("아이디 또는 비밀번호가 일치하지 않습니다"));
        
        // 2. 이메일 인증 확인
        if (!user.getIsVerified()) {
            throw new RuntimeException("이메일 인증이 완료되지 않았습니다");
        }
        
        // 3. 비밀번호 확인
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("아이디 또는 비밀번호가 일치하지 않습니다");
        }
        
        // 4. JWT 토큰 생성
        String accessToken = jwtUtil.generateToken(user.getLoginId(), user.getNickname());
        
        // 5. 응답 생성
        return LoginResponseDto.builder()
                .nickname(user.getNickname())
                .access_token(accessToken)
                .build();
    }
    
    /**
     * 로그아웃 (토큰 유효성 검증)
     * @param token JWT 토큰
     */
    @Transactional(readOnly = true)
    public void logout(String token) {
        // 1. 토큰 유효성 검증
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("유효하지 않은 토큰입니다");
        }
        
        // 2. 토큰에서 로그인 아이디 추출 및 사용자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 사용자입니다"));
        
        // JWT는 stateless이므로 실제 로그아웃 처리는 클라이언트에서 토큰 삭제
        // 여기서는 토큰이 유효한지만 확인
    }
    
    /**
     * 아이디 찾기 - 이메일로 인증 코드 전송
     * @param email 사용자 이메일
     */
    @Transactional
    public void findIdSendCode(String email) {
        // 1. 이메일로 사용자 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("해당 이메일로 가입된 계정이 없습니다"));
        
        // 2. 6자리 랜덤 인증 코드 생성
        Random random = new Random();
        long code = 100000 + random.nextInt(900000); // 100000 ~ 999999
        
        // 3. 코드 저장
        String codeHash = String.valueOf(code);
        
        FindIdCode findIdCode = FindIdCode.builder()
                .email(email)
                .loginId(user.getLoginId())
                .codeHash(codeHash)
                .expiredAt(LocalDateTime.now().plusMinutes(10)) // 10분 유효
                .build();
        
        findIdCodeRepository.save(findIdCode);
        
        // 4. 이메일 발송
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("forget0329@naver.com");
        message.setTo(email);
        message.setSubject("아이디 찾기 인증");
        message.setText("아이디 찾기 인증 코드: " + code + "\n\n이 코드는 10분간 유효합니다.");
        
        mailSender.send(message);
    }
    
    /**
     * 아이디 찾기 - 인증 코드 확인
     * @param email 사용자 이메일
     * @param code 인증 코드
     * @return 찾은 아이디
     */
    @Transactional
    public FindIdResponseDto findIdVerifyCode(String email, Long code) {
        // 1. 인증 코드 확인
        String codeHash = String.valueOf(code);
        FindIdCode findIdCode = findIdCodeRepository
                .findByEmailAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
                        email, codeHash, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("유효하지 않은 인증 코드입니다"));
        
        // 2. 인증 처리
        findIdCode.setVerifiedAt(LocalDateTime.now());
        findIdCodeRepository.save(findIdCode);
        
        // 3. 응답 생성
        return FindIdResponseDto.builder()
                .login_id(findIdCode.getLoginId())
                .build();
    }
    
    /**
     * 비밀번호 재설정 - 이메일로 인증 코드 전송
     * @param loginId 사용자 아이디
     * @param email 사용자 이메일
     */
    @Transactional
    public void passwordResetSendCode(String loginId, String email) {
        // 1. 아이디와 이메일로 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("가입되지 않은 사용자입니다"));
        
        // 2. 이메일 일치 확인
        if (!email.equals(user.getEmail())) {
            throw new RuntimeException("아이디와 이메일이 일치하지 않습니다");
        }
        
        // 3. 6자리 랜덤 인증 코드 생성
        Random random = new Random();
        long code = 100000 + random.nextInt(900000); // 100000 ~ 999999
        
        // 4. 코드 저장
        String codeHash = String.valueOf(code);
        
        PasswordResetCode resetCode = PasswordResetCode.builder()
                .loginId(loginId)
                .email(email)
                .codeHash(codeHash)
                .expiredAt(LocalDateTime.now().plusMinutes(10)) // 10분 유효
                .build();
        
        passwordResetCodeRepository.save(resetCode);
        
        // 5. 이메일 발송
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("forget0329@naver.com");
        message.setTo(email);
        message.setSubject("비밀번호 재설정 인증");
        message.setText("비밀번호 재설정 인증 코드: " + code + "\n\n이 코드는 10분간 유효합니다.");
        
        mailSender.send(message);
    }
    
    /**
     * 비밀번호 재설정 - 인증 코드 확인
     * @param loginId 사용자 아이디
     * @param email 사용자 이메일
     * @param code 인증 코드
     */
    @Transactional
    public void passwordResetVerifyCode(String loginId, String email, Long code) {
        // 1. 인증 코드 확인
        String codeHash = String.valueOf(code);
        PasswordResetCode resetCode = passwordResetCodeRepository
                .findByLoginIdAndEmailAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
                        loginId, email, codeHash, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("유효하지 않은 인증 코드입니다"));
        
        // 2. 인증 처리
        resetCode.setVerifiedAt(LocalDateTime.now());
        passwordResetCodeRepository.save(resetCode);
    }
    
    /**
     * 비밀번호 재설정 - 새 비밀번호로 변경
     * @param loginId 사용자 아이디
     * @param email 사용자 이메일
     * @param newPassword 새 비밀번호
     * @param confirmPassword 비밀번호 확인
     */
    @Transactional
    public void passwordResetConfirm(String loginId, String email, String newPassword, String confirmPassword) {
        // 1. 비밀번호 일치 확인
        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다");
        }
        
        // 2. 최근 인증된 코드 확인 (5분 이내)
        PasswordResetCode resetCode = passwordResetCodeRepository
                .findTopByLoginIdAndEmailAndVerifiedAtIsNotNullOrderByVerifiedAtDesc(loginId, email)
                .orElseThrow(() -> new RuntimeException("인증되지 않은 요청입니다"));
        
        // 3. 인증 유효시간 확인 (인증 후 5분 이내)
        if (resetCode.getVerifiedAt().plusMinutes(5).isBefore(LocalDateTime.now())) {
            throw new RuntimeException("인증 시간이 만료되었습니다. 다시 시도해주세요");
        }
        
        // 4. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 5. 비밀번호 암호화 및 변경
        String passwordHash = passwordEncoder.encode(newPassword);
        user.setPasswordHash(passwordHash);
        
        userRepository.save(user);
    }
}
