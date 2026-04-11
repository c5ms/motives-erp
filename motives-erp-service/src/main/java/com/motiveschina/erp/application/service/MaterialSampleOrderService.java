package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialSampleOrderConverter;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialSampleOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialSampleOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrder;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderItem;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderRepository;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialSampleOrderService {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final StyleRepository styleRepository;
    private final MaterialSampleOrderRepository materialSampleOrderRepository;

    private final MaterialSampleOrderConverter materialSampleOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public MaterialSampleOrderDto save(MaterialSampleOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(materialSampleOrderRepository::require)
            .orElseGet(MaterialSampleOrder::new);
        AssertionUtils.must(order.getStatus() == null || order.getStatus() == MaterialSampleOrderStatus.DRAFT, "非草稿不可编辑");

        order.setCategory(dto.getCategory());
        order.setApplyCategory(dto.getApplyCategory());
        order.setStyle(Optional.ofNullable(dto.getStyleId()).map(styleRepository::require).orElse(null));
        if (order.getStyle() != null) {
        }
        order.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        order.setCustomerDesignatedMaterial(dto.getCustomerDesignatedMaterial());
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setCurrency(dto.getCurrency());
        order.setBusinessRemark(dto.getBusinessRemark());
        order.setDevRemark(dto.getDevRemark());

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SAMPLE_ORDER));
            order.setStatus(MaterialSampleOrderStatus.DRAFT);
        }

        order.tidy();
        materialSampleOrderRepository.save(order);
        return materialSampleOrderRepository.findByIdWithItems(order.getId())
            .map(materialSampleOrderConverter::toDto)
            .orElseThrow();
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = materialSampleOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "非草稿不可删除");
        materialSampleOrderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public Page<MaterialSampleOrderDto> query(MaterialSampleOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialSampleOrder.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialSampleOrder.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getCategory()), (root, q, b) -> b.equal(root.get(MaterialSampleOrder.Fields.category), query.getCategory()))
            .and(CollectionUtils.isNotEmpty(query.getStatusIn()), (root, q, b) -> root.get(MaterialSampleOrder.Fields.status).in(query.getStatusIn()))
            .and(CollectionUtils.isEmpty(query.getStatusIn()) && Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialSampleOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(StringUtils.isNotBlank(query.getApplyCategory()), (root, q, b) -> b.like(root.get("applyCategory"), "%" + query.getApplyCategory().trim() + "%"))
            .getSpec();
        return materialSampleOrderRepository.findAll(spec, pageable).map(materialSampleOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSampleOrderDto submit(Long id) {
        var order = materialSampleOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialSampleOrderStatus.DRAFT, "非草稿不可提交");
        order.submit();
        materialSampleOrderRepository.save(order);
        return materialSampleOrderRepository.findByIdWithItems(id)
            .map(materialSampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSampleOrderDto start(Long id) {
        var order = materialSampleOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialSampleOrderStatus.PENDING, "仅已生效可开始办理");
        order.startProcess();
        materialSampleOrderRepository.save(order);
        return materialSampleOrderRepository.findByIdWithItems(id)
            .map(materialSampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialSampleOrderDto complete(Long id) {
        var order = materialSampleOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == MaterialSampleOrderStatus.ONGOING, "仅开发中可完成办理");
        order.completeProcess();
        materialSampleOrderRepository.save(order);
        return materialSampleOrderRepository.findByIdWithItems(id)
            .map(materialSampleOrderConverter::toDto)
            .orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialSampleOrderItemDto> saveItems(Long orderId, List<MaterialSampleOrderItemDto> itemDtos) {
        var order = materialSampleOrderRepository.findByIdWithItems(orderId).orElseThrow(() -> BusinessException.of("开发单不存在"));
        AssertionUtils.must(order.getStatus() == MaterialSampleOrderStatus.DRAFT || order.getStatus() == MaterialSampleOrderStatus.ONGOING, "仅草稿或办理中可保存明细");
        if (itemDtos == null) {
            itemDtos = new ArrayList<>();
        }
        var saved = new ArrayList<MaterialSampleOrderItem>();
        boolean developing = order.getStatus() == MaterialSampleOrderStatus.ONGOING;

        for (MaterialSampleOrderItemDto dto : itemDtos) {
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
        materialSampleOrderRepository.save(order);
        return saved.stream().map(materialSampleOrderConverter::toItemDto).toList();
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = materialSampleOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == MaterialSampleOrderStatus.DRAFT, "非草稿不可删除明细");
        order.removeItems(itemIds);
        order.tidy();
        materialSampleOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialSampleOrderDto> getById(Long id) {
        return materialSampleOrderRepository.findByIdWithItems(id).map(materialSampleOrderConverter::toDto);
    }

    public Optional<MaterialSampleOrderDto> getByNo(OrderNo no) {
        return materialSampleOrderRepository.findByNo(no)
            .flatMap(o -> materialSampleOrderRepository.findByIdWithItems(o.getId()))
            .map(materialSampleOrderConverter::toDto);
    }

}
