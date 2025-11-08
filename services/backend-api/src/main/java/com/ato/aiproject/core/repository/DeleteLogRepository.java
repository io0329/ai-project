package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.DeleteLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeleteLogRepository extends JpaRepository<DeleteLog, Long> {
    
    // 전체 삭제 로그 조회 (페이징)
    Page<DeleteLog> findAllByOrderByDeletedAtDesc(Pageable pageable);
    
    // 전체 삭제 로그 조회 (페이징 없음)
    List<DeleteLog> findAllByOrderByDeletedAtDesc();
    
    // 특정 관리자의 삭제 로그 조회 (페이징)
    Page<DeleteLog> findByAdminIdOrderByDeletedAtDesc(Long adminId, Pageable pageable);
    
    // 특정 관리자의 삭제 로그 조회 (페이징 없음)
    List<DeleteLog> findByAdminIdOrderByDeletedAtDesc(Long adminId);
}

