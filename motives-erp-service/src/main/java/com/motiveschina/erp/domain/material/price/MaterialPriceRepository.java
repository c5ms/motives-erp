package com.motiveschina.erp.domain.material.price;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialPriceRepository extends DomainRepository<MaterialPrice, Long>, JpaSpecificationExecutor<MaterialPrice> {

    List<MaterialPrice> findByMaterial_IdAndStatus(Long materialId, MaterialPriceStatus status);

    List<MaterialPrice> findByMaterial_IdAndStatusAndCurrency(Long materialId, MaterialPriceStatus status, String currency);

    List<MaterialPrice> findByMaterial_IdAndPriceTypeAndStatus(Long materialId, MaterialPriceType priceType, MaterialPriceStatus status);

    List<MaterialPrice> findByMaterial_IdAndPriceTypeAndCustomer_IdAndStatus(Long materialId, MaterialPriceType priceType, Long customerId, MaterialPriceStatus status);

    List<MaterialPrice> findByMaterial_IdAndPriceTypeAndCustomer_Id(Long materialId, MaterialPriceType priceType, Long customerId);

    List<MaterialPrice> findByMaterial_IdAndPriceTypeAndCustomer_IdAndStatusNot(Long materialId, MaterialPriceType priceType, Long customerId, MaterialPriceStatus status);
}