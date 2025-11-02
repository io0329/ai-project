package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.Suggestion;
import com.ato.aiproject.core.entity.SuggestionReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SuggestionReplyRepository extends JpaRepository<SuggestionReply, Long> {
    
    // 특정 문의에 대한 답변 조회
    Optional<SuggestionReply> findBySuggestion(Suggestion suggestion);
}
