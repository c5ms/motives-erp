package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceRepository;
import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 物料价格业务协调器
 * 职责：封装物料价格审批相关的核心业务逻辑
 */
@Component
@RequiredArgsConstructor
public class MaterialPriceManager {

    private final MaterialPriceRepository materialPriceRepository;

/**
     * 审批通过物料价格
     * 规则：多价格可以共存，不需要自动禁用旧价格
     */
    public void agree(MaterialPrice materialPrice) {
        materialPrice.approve();
        materialPriceRepository.save(materialPrice);
    }
}