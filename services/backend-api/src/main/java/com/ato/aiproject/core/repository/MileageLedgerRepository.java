package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.MileageLedger;
import com.ato.aiproject.core.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MileageLedgerRepository extends JpaRepository<MileageLedger, Long> {
    
    // 사용자의 마일리지 내역 조회 (페이징)
    Page<MileageLedger> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    // 사용자의 마일리지 내역 전체 조회 (최신순)
    List<MileageLedger> findByUserOrderByCreatedAtDesc(User user);
}
