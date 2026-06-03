package com.motiveschina.erp.domain.shipment.imp;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 进口单仓储
 * 定位：数据访问层
 */
public interface ImportOrderRepository extends JpaRepository<ImportOrder, Long> {
}