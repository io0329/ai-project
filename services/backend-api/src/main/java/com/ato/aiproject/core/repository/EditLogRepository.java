package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.EditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EditLogRepository extends JpaRepository<EditLog, Long> {
    
    // 전체 로그 조회 (페이징)
    Page<EditLog> findAllByOrderByEditedAtDesc(Pageable pageable);
    
    // 전체 로그 조회 (페이징 없음)
    List<EditLog> findAllByOrderByEditedAtDesc();
    
    // 특정 관리자의 로그 조회 (페이징)
    Page<EditLog> findByEditorIdAndEditorTypeOrderByEditedAtDesc(Long editorId, EditLog.EditorType editorType, Pageable pageable);
    
    // 특정 관리자의 로그 조회 (페이징 없음)
    List<EditLog> findByEditorIdAndEditorTypeOrderByEditedAtDesc(Long editorId, EditLog.EditorType editorType);
}
