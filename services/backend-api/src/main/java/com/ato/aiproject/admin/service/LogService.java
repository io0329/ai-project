package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.ActivityLogDataDto;
import com.ato.aiproject.admin.dto.ActivityLogItemDto;
import com.ato.aiproject.admin.dto.ActivityLogResponseDto;
import com.ato.aiproject.core.entity.Admin;
import com.ato.aiproject.core.entity.DeleteLog;
import com.ato.aiproject.core.entity.EditLog;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.DeleteLogRepository;
import com.ato.aiproject.core.repository.EditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogService {
    
    private final EditLogRepository editLogRepository;
    private final DeleteLogRepository deleteLogRepository;
    private final AdminRepository adminRepository;
    private final JwtUtil jwtUtil;
    
    private static final int PAGE_SIZE = 10;  // 한 페이지당 10개
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 활동 로그 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (null이면 전체 조회)
     * @param adminId 필터링할 관리자 ID (null이면 전체 조회)
     * @return 활동 로그 목록
     */
    @Transactional(readOnly = true)
    public ActivityLogResponseDto getActivityLogs(String token, Integer page, Long adminId) {
        // 1. JWT 토큰 검증 (관리자 권한 확인)
        String loginId = jwtUtil.getLoginIdFromToken(token);
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));
        
        // 2. EditLog와 DeleteLog 조회
        List<EditLog> editLogs;
        List<DeleteLog> deleteLogs;
        
        if (adminId != null) {
            // 특정 관리자의 로그만 조회
            editLogs = editLogRepository.findByEditorIdAndEditorTypeOrderByEditedAtDesc(
                    adminId, EditLog.EditorType.ADMIN);
            deleteLogs = deleteLogRepository.findByAdminIdOrderByDeletedAtDesc(adminId);
        } else {
            // 전체 로그 조회
            editLogs = editLogRepository.findAllByOrderByEditedAtDesc();
            deleteLogs = deleteLogRepository.findAllByOrderByDeletedAtDesc();
        }
        
        // 3. 두 로그를 합쳐서 시간순 정렬
        List<ActivityLogItemDto> allLogs = new ArrayList<>();
        
        // EditLog 변환
        allLogs.addAll(editLogs.stream()
                .map(this::convertEditLogToDto)
                .collect(Collectors.toList()));
        
        // DeleteLog 변환
        allLogs.addAll(deleteLogs.stream()
                .map(this::convertDeleteLogToDto)
                .collect(Collectors.toList()));
        
        // 시간순 정렬 (최신순)
        allLogs.sort((a, b) -> b.getEdited_at().compareTo(a.getEdited_at()));
        
        // 4. 페이징 처리
        int totalPages = 0;
        List<ActivityLogItemDto> logItems;
        
        if (page != null) {
            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, allLogs.size());
            logItems = allLogs.subList(start, end);
            totalPages = (int) Math.ceil((double) allLogs.size() / PAGE_SIZE);
        } else {
            logItems = allLogs;
        }
        
        // 5. 응답 생성
        ActivityLogDataDto data = ActivityLogDataDto.builder()
                .total_pages(totalPages)
                .logs(logItems)
                .build();
        
        return ActivityLogResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("활동 로그 조회 성공")
                .data(data)
                .build();
    }
    
    /**
     * EditLog를 ActivityLogItemDto로 변환
     */
    private ActivityLogItemDto convertEditLogToDto(EditLog log) {
        // 관리자 정보 조회
        String adminLoginId = "";
        String adminName = "";
        
        if (log.getEditorType() == EditLog.EditorType.ADMIN) {
            Admin admin = adminRepository.findById(log.getEditorId()).orElse(null);
            if (admin != null) {
                adminLoginId = admin.getLoginId();
                adminName = admin.getName();
            }
        }
        
        return ActivityLogItemDto.builder()
                .log_id(log.getId())
                .admin_id(adminLoginId)
                .admin_name(adminName)
                .target_table(log.getEditedTable())
                .target_id(String.valueOf(log.getEditedId()))
                .target_column(log.getEditedColumn())
                .target_value(log.getAfterValue())
                .comment(log.getDescription())
                .edited_at(log.getEditedAt().format(DATE_FORMATTER))
                .build();
    }
    
    /**
     * DeleteLog를 ActivityLogItemDto로 변환
     */
    private ActivityLogItemDto convertDeleteLogToDto(DeleteLog log) {
        // 관리자 정보 조회
        String adminLoginId = "";
        String adminName = "";
        
        Admin admin = adminRepository.findById(log.getAdminId()).orElse(null);
        if (admin != null) {
            adminLoginId = admin.getLoginId();
            adminName = admin.getName();
        }
        
        return ActivityLogItemDto.builder()
                .log_id(log.getId())
                .admin_id(adminLoginId)
                .admin_name(adminName)
                .target_table(log.getDeletedTable())
                .target_id(String.valueOf(log.getDeletedId()))
                .target_column("DELETE")  // 삭제는 특별 표시
                .target_value("")
                .comment(log.getReason())
                .edited_at(log.getDeletedAt().format(DATE_FORMATTER))
                .build();
    }
}
