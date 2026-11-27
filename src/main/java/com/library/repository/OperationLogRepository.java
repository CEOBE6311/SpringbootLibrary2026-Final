package com.library.repository;

import com.library.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationLogRepository extends JpaRepository<OperationLog, String> {
    Page<OperationLog> findAllByOrderByCreateTimeDesc(Pageable pageable);
}
