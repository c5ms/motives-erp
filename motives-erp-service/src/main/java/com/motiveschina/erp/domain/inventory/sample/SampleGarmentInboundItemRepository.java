package com.motiveschina.erp.domain.inventory.sample;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SampleGarmentInboundItemRepository extends JpaRepository<SampleGarmentInboundItem, Long> {
    List<SampleGarmentInboundItem> findByInboundId(Long inboundId);
}