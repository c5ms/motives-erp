package com.motiveschina.erp.domain.inventory.sample;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleGarmentOutboundRepository extends JpaRepository<SampleGarmentOutbound, Long>, JpaSpecificationExecutor<SampleGarmentOutbound> {
}