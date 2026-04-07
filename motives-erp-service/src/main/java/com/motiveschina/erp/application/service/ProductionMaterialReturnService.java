package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionMaterialReturnConverter;
import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.service.manager.MaterialCalculator;
import com.motiveschina.erp.application.service.manager.StockManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionMaterialReturnService {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final ProductionMaterialReturnConverter productionMaterialReturnConverter;
    private final MaterialCalculator materialCalculator;
    private final StockManager stockManager;

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto create(CreateProductionMaterialReturnCommand command) {
        var schedule = productionScheduleRepository.require(command.getProductionScheduleId());
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已核料，不可再次发起");
        AssertionUtils.must(productionMaterialReturnRepository.findByProductionScheduleId(schedule.getId()).isEmpty(), "该排产已存在核料单，不可重复创建");

        var bulkOrder = schedule.getBulkOrder();
        AssertionUtils.must(bulkOrder != null, "排产未关联大货订单");

        var returnDoc = new ProductionMaterialReturn();
        returnDoc.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_FACTORY_MATERIAL_RETURN));
        returnDoc.setFactory(schedule.getFactory());
        returnDoc.setCustomer(schedule.getCustomer());
        returnDoc.setBulkOrderId(bulkOrder.getId());
        returnDoc.setProductionScheduleId(schedule.getId());

        productionMaterialReturnRepository.save(returnDoc);

        var requests = productionMaterialRequestRepository.findByScheduleId(schedule.getId());
        AssertionUtils.mustNot(requests.isEmpty(), "该排产无物料需求，无法核料");

        for (ProductionMaterialRequest request : requests) {
            if (request.getReceivedQty() == null || request.getReceivedQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            request.setReturnDoc(returnDoc);
            
            // 计算理论消耗 = 分SKU计算（已走货数量 × 大货单耗）
            BigDecimal expectedConsumeQty = materialCalculator.calculateExpectedConsumeQty(request);
            request.setExpectedConsumeQty(expectedConsumeQty);
            
            // 计算理论余料 = 收到数量 - 理论消耗
            BigDecimal expectedRemainQty = request.getReceivedQty().subtract(expectedConsumeQty);
            request.setExpectedRemainQty(expectedRemainQty.max(BigDecimal.ZERO));
        }
        productionMaterialRequestRepository.saveAll(requests);

        boolean hasValidRequest = requests.stream()
            .anyMatch(r -> r.getReceivedQty() != null && r.getReceivedQty().compareTo(BigDecimal.ZERO) > 0);
        AssertionUtils.must(hasValidRequest, "该排产无已收料物料，无法核料");

        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Page<ProductionMaterialReturnDto> query(ProductionMaterialReturnQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionMaterialReturn.class)
            .and(Objects.nonNull(query.getProductionScheduleId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.productionScheduleId), query.getProductionScheduleId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.status), query.getStatus()))
            .getSpec();
        var page = productionMaterialReturnRepository.findAll(spec, pageable);
        return page.map(productionMaterialReturnConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);

        var requests = productionMaterialRequestRepository.findByReturnId(id);
        for (var request : requests) {
            request.setReturnDoc(null);
            request.setActualRemainQty(null);
            request.setActualConsumeQty(null);
            request.setReturnTime(null);
            request.setReturnBy(null);
            request.setBusinessRemark(null);
            request.setFactoryRemark(null);
        }
        productionMaterialRequestRepository.saveAll(requests);

        productionMaterialReturnRepository.delete(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.PENDING);
        productionScheduleRepository.save(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(Long id, List<ProductionMaterialRequestDto> itemDtos) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可修改明细");

        for (var dto : itemDtos) {
            if (dto.getId() == null) {
                continue;
            }
            var request = productionMaterialRequestRepository.findById(dto.getId()).orElse(null);
            if (request == null) {
                continue;
            }
            if (dto.getActualRemainQty() != null) {
                request.setActualRemainQty(dto.getActualRemainQty());
            }
            if (dto.getBusinessRemark() != null) {
                request.setBusinessRemark(dto.getBusinessRemark());
            }
            if (dto.getFactoryRemark() != null) {
                request.setFactoryRemark(dto.getFactoryRemark());
            }
            request.tidyReturn();
        }
        productionMaterialRequestRepository.saveAll(
            productionMaterialRequestRepository.findByReturnId(id)
        );

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto submit(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可提交");

        var requests = productionMaterialRequestRepository.findByReturnId(id);
        boolean allItemsHaveRemainQty = requests.stream()
            .allMatch(item -> item.getActualRemainQty() != null);
        AssertionUtils.must(allItemsHaveRemainQty, "请填写所有物料的实际余量后再提交");

        for (var request : requests) {
            request.tidyReturn();
            request.setReturnTime(LocalDateTime.now());
        }
        productionMaterialRequestRepository.saveAll(requests);

        returnDoc.setStatus(ProductionMaterialReturnStatus.COMPLETED);
        productionMaterialReturnRepository.save(returnDoc);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.COMPLETED);
        productionScheduleRepository.save(schedule);

        // 调用 StockManager 生成余料库存
        stockManager.processProductionReturn(returnDoc, requests);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto revoke(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        returnDoc.setStatus(ProductionMaterialReturnStatus.CANCELED);
        productionMaterialReturnRepository.save(returnDoc);

        var requests = productionMaterialRequestRepository.findByReturnId(id);
        for (var request : requests) {
            request.setReturnTime(null);
            request.setReturnBy(null);
        }
        productionMaterialRequestRepository.saveAll(requests);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);

        // 调用 StockManager 扣减生成的余料库存
        stockManager.revokeProductionReturn(returnDoc);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionMaterialReturnDto> getById(Long id) {
        return productionMaterialReturnRepository.findById(id).map(productionMaterialReturnConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> getRequests(Long returnId) {
        return productionMaterialRequestRepository.findByReturnId(returnId).stream()
            .map(productionMaterialReturnConverter::toRequestDto)
            .toList();
    }
}