package com.inventry.repository;

import com.inventry.model.WarehouseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseHistoryRepository extends JpaRepository<WarehouseHistory, Long> {
    //    fetch all warehouse history with pagination
    Page<WarehouseHistory> findAll(Pageable pageable);
}

