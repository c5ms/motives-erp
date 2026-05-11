package com.motiveschina.erp.domain.inventory.sample;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SampleGarmentOutboundItemRepository extends JpaRepository<SampleGarmentOutboundItem, Long>, JpaSpecificationExecutor<SampleGarmentOutboundItem> {
}