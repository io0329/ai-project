package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.Suggestion;
import com.ato.aiproject.core.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {
    
    // 특정 사용자의 문의 목록 조회 (전체)
    List<Suggestion> findByUserOrderByCreatedAtDesc(User user);
    
    // 특정 사용자의 문의 목록 조회 (페이징)
    Page<Suggestion> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    // 전체 문의 목록 조회 (페이징)
    Page<Suggestion> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    // 카테고리별 문의 목록 조회 (페이징)
    Page<Suggestion> findByCategoryOrderByCreatedAtDesc(Suggestion.SuggestionCategory category, Pageable pageable);
    
    // 제목 또는 내용에 키워드 포함된 문의 검색 (페이징)
    @Query("SELECT s FROM Suggestion s WHERE s.title LIKE %:keyword% OR s.content LIKE %:keyword% ORDER BY s.createdAt DESC")
    Page<Suggestion> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    // 제목 또는 내용에 키워드 포함 + 카테고리 필터 (페이징)
    @Query("SELECT s FROM Suggestion s WHERE (s.title LIKE %:keyword% OR s.content LIKE %:keyword%) AND s.category = :category ORDER BY s.createdAt DESC")
    Page<Suggestion> searchByKeywordAndCategory(@Param("keyword") String keyword, @Param("category") Suggestion.SuggestionCategory category, Pageable pageable);
}
