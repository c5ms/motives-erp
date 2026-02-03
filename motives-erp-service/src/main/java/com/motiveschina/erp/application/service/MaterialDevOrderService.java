package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialDevOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.material.develop.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialDevOrderService {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialDevOrderRepository materialDevOrderRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrder save(MaterialDevOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialDevOrderRepository::require)
            .orElseGet(MaterialDevOrder::new);
        AssertionUtils.must(order.getStatus() == null || order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可编辑");

        order.setCategory(dto.getCategory());
        order.setApplyCategory(dto.getApplyCategory());
        order.setStyleNo(dto.getStyleNo());
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setCustomerDesignatedMaterial(dto.getCustomerDesignatedMaterial());
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setCurrency(dto.getCurrency());
        order.setBusinessRemark(dto.getBusinessRemark());
        order.setDevRemark(dto.getDevRemark());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.MATERIAL_DEV_ORDER));
            order.setStatus(MaterialDevOrderStatus.DRAFT);
        }

        order.tidy();
        return materialDevOrderRepository.save(order);
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "非草稿不可删除");
        materialDevOrderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDevOrder> query(MaterialDevOrderQuery query, Pageable pageable) {
        var filter = MaterialDevOrderFilter.builder()
            .customerId(query.getCustomerId())
            .category(query.getCategory())
            .status(query.getStatus())
            .statusIn(query.getStatusIn())
            .build();
        return materialDevOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrder submit(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可提交");
        order.submit();
        return materialDevOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrder start(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.EFFECTIVE, "仅已生效可开始办理");
        order.startProcess();
        return materialDevOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevOrder complete(Long id) {
        var order = materialDevOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DEVELOPING, "仅开发中可完成办理");
        order.completeProcess();
        return materialDevOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialDevOrderItem> saveItems(Long orderId, List<MaterialDevOrderItemDto> itemDtos) {
        var order = materialDevOrderRepository.findByIdWithItems(orderId).orElseThrow(() -> NotFoundException.of("开发单不存在"));
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT || order.getStatus() == MaterialDevOrderStatus.DEVELOPING, "仅草稿或办理中可保存明细");
        if (itemDtos == null) {
            itemDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialDevOrderItem>();
        boolean developing = order.getStatus() == MaterialDevOrderStatus.DEVELOPING;

        for (MaterialDevOrderItemDto dto : itemDtos) {
            var item = Optional.ofNullable(dto.getId())
                .flatMap(order::findItem)
                .orElseGet(order::createItem);
            item.setDevRequirement(dto.getDevRequirement());
            item.setMaterialCode(dto.getMaterialCode());
            item.setColor(dto.getColor());
            item.setSampleQty(dto.getSampleQty());
            item.setUnitConsumption(dto.getUnitConsumption());
            item.setUseUnit(dto.getUseUnit());
            item.setApplyQty(dto.getApplyQty());
            item.setSampleCategory(dto.getSampleCategory());
            item.setCurrency(order.getCurrency());

            if (developing) {
                item.setSupplier(supplierRepository.require(dto.getSupplierId()));
                item.setDeliveryDate(dto.getDeliveryDate());
                item.setSettlementMethod(dto.getSettlementMethod());
                item.setInvoiceType(dto.getInvoiceType());
                item.setCurrency(dto.getCurrency());
                item.setBulkUnitPrice(dto.getBulkUnitPrice());
                item.setSampleUnitPrice(dto.getSampleUnitPrice());
                item.setPilotRunFee(dto.getPilotRunFee());
                item.setPlateFee(dto.getPlateFee());
                item.setOtherFee(dto.getOtherFee());
                item.setSavedAmount(dto.getSavedAmount());
                item.setRemark(dto.getRemark());
                item.tidy();
            }
            saved.add(item);

        }
        order.tidy();
        materialDevOrderRepository.save(order);
        return saved;
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = materialDevOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialDevOrderStatus.DRAFT, "非草稿不可删除明细");
        order.removeItems(itemIds);
        order.tidy();
        materialDevOrderRepository.save(order);
    }

}
