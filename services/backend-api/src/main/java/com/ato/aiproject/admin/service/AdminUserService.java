package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.AdminCreateUserRequestDto;
import com.ato.aiproject.admin.dto.AdminUpdateUserRequestDto;
import com.ato.aiproject.admin.dto.AdminUpdateUserResponseDto;
import com.ato.aiproject.admin.dto.AdminUserDetailDto;
import com.ato.aiproject.admin.dto.AdminUserItemDto;
import com.ato.aiproject.admin.dto.AdminUsersResponseDto;
import com.ato.aiproject.admin.dto.NewUserInfoDto;
import com.ato.aiproject.core.entity.Admin;
import com.ato.aiproject.core.entity.EditLog;
import com.ato.aiproject.core.entity.DeleteLog;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.EditLogRepository;
import com.ato.aiproject.core.repository.DeleteLogRepository;
import com.ato.aiproject.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUserService {
    
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final EditLogRepository editLogRepository;
    private final DeleteLogRepository deleteLogRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 신규 사용자 추가 (관리자)
     * @param token JWT 토큰 (관리자)
     * @param dto 신규 사용자 정보
     * @return 생성된 사용자 정보
     */
    @Transactional
    public NewUserInfoDto createUser(String token, AdminCreateUserRequestDto dto) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 아이디 중복 체크
        if (userRepository.existsByLoginId(dto.getLogin_id())) {
            throw new RuntimeException("이미 존재하는 아이디입니다");
        }
        
        // 3. 비밀번호 암호화
        String passwordHash = passwordEncoder.encode(dto.getPassword());
        
        // 4. 사용자 생성
        User newUser = User.builder()
                .loginId(dto.getLogin_id())
                .passwordHash(passwordHash)
                .passwordAlgo("BCrypt")
                .isVerified(true)  // 관리자가 생성하는 사용자는 자동 인증
                .nickname(dto.getNickname())
                .email(null)  // 선택 사항
                .birthDate(null)  // 선택 사항
                .sex(null)  // 선택 사항
                .balanceMileage(0)  // 초기 마일리지 0
                .role(1)  // 일반 사용자
                .build();
        
        User savedUser = userRepository.save(newUser);
        
        // 5. 로그 기록
        saveEditLog(admin.getId(), EditLog.ActionType.INSERT, "USERS", savedUser.getId(), 
                   "LOGIN_ID","", savedUser.getLoginId(), "신규 사용자 추가: " + savedUser.getLoginId());
        
        // 6. 응답 DTO 생성
        return NewUserInfoDto.builder()
                .id(savedUser.getId())
                .login_id(savedUser.getLoginId())
                .build();
    }
    
    /**
     * 전체 사용자 목록 조회
     * @param token JWT 토큰 (관리자)
     * @param page 페이지 번호 (Optional, null이면 전체 조회)
     * @return 사용자 목록
     */
    @Transactional(readOnly = true)
    public AdminUsersResponseDto getAllUsers(String token, Integer page) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 사용자 목록 조회
        List<User> users;
        if (page == null) {
            // 전체 조회 (created_at 내림차순)
            users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        } else {
            // 페이징 조회 (20개씩, created_at 내림차순)
            Pageable pageable = PageRequest.of(page, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<User> userPage = userRepository.findAll(pageable);
            users = userPage.getContent();
        }
        
        // 3. DTO 변환
        List<AdminUserItemDto> userItems = users.stream()
                .map(user -> AdminUserItemDto.builder()
                        .user_id(user.getId())
                        .login_id(user.getLoginId())
                        .nickname(user.getNickname())
                        .created_at(user.getCreatedAt().format(DATE_TIME_FORMATTER))
                        .build())
                .collect(Collectors.toList());
        
        return AdminUsersResponseDto.builder()
                .users(userItems)
                .build();
    }
    
    /**
     * 특정 사용자 상세 정보 조회
     * @param token JWT 토큰 (관리자)
     * @param userId 조회할 사용자 ID
     * @return 사용자 상세 정보
     */
    @Transactional(readOnly = true)
    public AdminUserDetailDto getUserDetail(String token, Long userId) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. DTO 변환
        return AdminUserDetailDto.builder()
                .user_id(user.getId())
                .login_id(user.getLoginId())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .birth_date(user.getBirthDate() != null ? user.getBirthDate().toString() : null)
                .sex(user.getSex())
                .balance_mileage(user.getBalanceMileage())
                .created_at(user.getCreatedAt().format(DATE_TIME_FORMATTER))
                .updated_at(user.getUpdatedAt().format(DATE_TIME_FORMATTER))
                .build();
    }
    
    /**
     * 사용자 정보 수정 (관리자)
     * @param token JWT 토큰 (관리자)
     * @param userId 수정할 사용자 ID
     * @param dto 수정할 정보
     * @return 수정된 사용자 정보
     */
    @Transactional
    public AdminUpdateUserResponseDto updateUser(String token, Long userId, AdminUpdateUserRequestDto dto) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));

        boolean hasChanges = false;
        // 3. 닉네임 수정 (Optional)
        if (dto.getNickname() != null && !dto.getNickname().trim().isEmpty()) {
        String oldNickname = user.getNickname(); // <-- 1. 수정 전 값 확보
        String newNickname = dto.getNickname().trim();

        if (!newNickname.equals(oldNickname)) {
            user.setNickname(newNickname); // <-- 2. 실제 값 변경
            saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "USERS", userId,
                       "NICKNAME", oldNickname, newNickname, "사용자 닉네임 수정"); // <-- 3. beforeValue 전달
            hasChanges = true;
        }
    }
        
        // 4. 역할/정지 상태 수정
    if (dto.getRole() != null) {
        Integer oldRole = user.getRole(); // <-- 1. 수정 전 값 확보 (1 또는 0)
        Integer newRole = dto.getRole() ? 1 : 0;

        if (!newRole.equals(oldRole)) {
            user.setRole(newRole); // <-- 2. 실제 값 변경
            String oldRoleStr = oldRole == 1 ? "사용" : "정지";
            String newRoleStr = newRole == 1 ? "사용" : "정지";
            saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "USERS", userId,
                       "ROLE", oldRoleStr, newRoleStr, "사용자 상태 수정"); // <-- 3. beforeValue 전달
            hasChanges = true;
        }
        }
        
        // 5. 마일리지 잔액 수정 (Optional)
        if (dto.getBalance_mileage() != null) {
        Integer oldBalance = user.getBalanceMileage(); // <-- 1. 수정 전 값 확보
        Integer newBalance = dto.getBalance_mileage();

        if (newBalance < 0) {
            throw new RuntimeException("마일리지는 0 이상이어야 합니다");
        }

        if (!newBalance.equals(oldBalance)) {
            user.setBalanceMileage(newBalance); // <-- 2. 실제 값 변경
            saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "USERS", userId,
                       "BALANCE_MILEAGE", String.valueOf(oldBalance), String.valueOf(newBalance), "사용자 마일리지 수정"); // <-- 3. beforeValue 전달
            hasChanges = true;
        }
        }
        
        // 6. 변경사항 저장
        if (hasChanges) {
        userRepository.save(user);
    }
        
        // 7. 응답 DTO 생성
        return AdminUpdateUserResponseDto.builder()
                .id(user.getId())
                .login_id(user.getLoginId())
                .nickname(user.getNickname())
                .balance_mileage(user.getBalanceMileage())
                .build();
    }
    
    /**
     * 사용자 계정 삭제 (관리자)
     * @param token JWT 토큰 (관리자)
     * @param userId 삭제할 사용자 ID
     */
    @Transactional
    public void deleteUser(String token, Long userId) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        String userLoginId = user.getLoginId();
        
        // 3. 사용자 삭제 (연관된 데이터는 ON DELETE CASCADE로 자동 삭제됨)
        userRepository.delete(user);
        
        // 4. 삭제 로그 기록
        saveDeleteLog(admin.getId(), "USERS", userId, "사용자 삭제: " + userLoginId);
    }

    /**
     * 수정 로그 저장
     */
    private void saveEditLog(Long adminId, EditLog.ActionType action, String tableName, 
                            Long targetId, String column, String beforeValue, String afterValue, String description) {
        EditLog log = EditLog.builder()
                .editorType(EditLog.EditorType.ADMIN)
                .editorId(adminId)
                .action(action)
                .editedTable(tableName)
                .editedId(targetId)
                .editedColumn(column)
                .beforeValue(beforeValue)
                .afterValue(afterValue)
                .editedAt(LocalDateTime.now())
                .description(description)
                .build();
        
        editLogRepository.save(log);
    }

    /**
     * 삭제 로그 저장
     */
    private void saveDeleteLog(Long adminId, String tableName, Long targetId, String reason) {
        DeleteLog log = DeleteLog.builder()
                .adminId(adminId)
                .deletedTable(tableName)
                .deletedId(targetId)
                .deletedAt(LocalDateTime.now())
                .reason(reason)
                .build();
        
        deleteLogRepository.save(log);
    }
}
