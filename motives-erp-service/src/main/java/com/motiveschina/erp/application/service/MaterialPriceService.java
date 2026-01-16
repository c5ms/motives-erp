package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.MaterialPriceSaveCommand;
import com.motiveschina.erp.application.model.query.MaterialPriceQuery;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import com.motiveschina.erp.domain.common.material.MaterialPriceFilter;
import com.motiveschina.erp.domain.common.material.MaterialPriceRepository;
import com.motiveschina.erp.domain.common.material.MaterialPriceStatus;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MaterialPriceService {

    private final MaterialPriceRepository materialPriceRepository;
    private final MaterialRepository materialRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice save(MaterialPriceSaveCommand command) {
        var material = materialRepository.require(command.getMaterialId());
        var price = new MaterialPrice();
        price.setMaterial(material);
        price.setPrice(command.getPrice());
        price.setStatus(MaterialPriceStatus.DRAFT);
        price.setRegisterDate(LocalDate.now());
        materialPriceRepository.save(price);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice submit(Long id) {
        var price = materialPriceRepository.require(id);
        var material = price.getMaterial();
        materialPriceRepository.updateStatusByMaterialId(material.getId(), MaterialPriceStatus.DISABLED);
        price.submit();
        material.setPurchasePrice(price.getPrice());
        materialRepository.save(material);
        materialPriceRepository.save(price);
        return price;
    }

    @Transactional(readOnly = true)
    public Page<MaterialPrice> query(MaterialPriceQuery query, Pageable pageable) {
        var filter = MaterialPriceFilter.builder()
            .materialId(query.getMaterialId())
            .type(query.getType())
            .supplierProductNo(query.getSupplierProductNo())
            .internalMaterialNo(query.getInternalMaterialNo())
            .supplierId(query.getSupplierId())
            .status(query.getStatus())
            .build();
        return materialPriceRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public MaterialPrice getById(Long id) {
        return materialPriceRepository.require(id);
    }
}
