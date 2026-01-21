package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.MaterialPriceSaveCommand;
import com.motiveschina.erp.application.model.query.MaterialPriceQuery;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import com.motiveschina.erp.domain.common.material.MaterialPriceFilter;
import com.motiveschina.erp.domain.common.material.MaterialPriceRepository;
import com.motiveschina.erp.domain.common.material.MaterialPriceStatus;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialPriceService {

    private final MaterialPriceRepository materialPriceRepository;
    private final MaterialRepository materialRepository;
    private final CustomerRepository customerRepository;


    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice save(MaterialPriceSaveCommand command) {
        var material = materialRepository.require(command.getMaterialId());

        // 验证：如果exclusive为true，customerId必须提供
        AssertionUtils.must(!BooleanUtils.isTrue(command.getExclusive()) || command.getCustomerId() != null, "客户独享标记为true时，客户ID不能为空");

        var price = new MaterialPrice();
        price.setMaterial(material);
        price.setPrice(command.getPrice());
        price.setSpecialPrice(BooleanUtils.isTrue(command.getSpecialPrice()));
        price.setExclusive(BooleanUtils.isTrue(command.getExclusive()));

        if (command.getCustomerId() != null) {
            var customer = customerRepository.require(command.getCustomerId());
            price.setCustomer(customer);
        }

        price.setStatus(MaterialPriceStatus.DRAFT);
        price.setRegisterDate(LocalDate.now());
        price.tidy();
        materialPriceRepository.save(price);
        return price;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPrice submit(Long id) {
        var price = materialPriceRepository.require(id);

        // 根据code找到相同组合的其他价格（排除当前价格），并将它们标记为禁用
        List<MaterialPrice> sameCodePrices = materialPriceRepository.findByCodeAndIdNot(price.getCode(), price.getId());
        sameCodePrices.forEach(MaterialPrice::disable);
        materialPriceRepository.saveAll(sameCodePrices);

        // 提交当前价格
        price.submit();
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
            .purchaseCurrency(query.getPurchaseCurrency())
            .specialPrice(query.getSpecialPrice())
            .exclusive(query.getExclusive())
            .invoiceName(query.getInvoiceName())
            .build();
        return materialPriceRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public MaterialPrice getById(Long id) {
        return materialPriceRepository.require(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var price = materialPriceRepository.require(id);
        AssertionUtils.must(price.getStatus() == MaterialPriceStatus.DRAFT, "只能删除草稿状态的价格");
        materialPriceRepository.delete(price);
    }

    @Transactional(readOnly = true)
    public List<MaterialPrice> listByMaterialId(Long materialId) {
        var filter = MaterialPriceFilter.builder()
            .materialId(materialId)
            .status(MaterialPriceStatus.ENABLED)
            .build();
        return materialPriceRepository.query(filter, Pageable.unpaged()).getContent();
    }
}
