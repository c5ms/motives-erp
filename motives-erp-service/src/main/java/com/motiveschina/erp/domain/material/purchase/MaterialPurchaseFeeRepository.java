package com.motiveschina.erp.domain.material.purchase;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialPurchaseFeeRepository extends JpaRepository<MaterialPurchaseFee, Long> {

    List<MaterialPurchaseFee> findByBulkOrderIdOrderByIdDesc(Long bulkOrderId);
}

