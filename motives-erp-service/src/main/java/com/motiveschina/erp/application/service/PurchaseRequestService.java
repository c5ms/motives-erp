package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.PurchaseRequestConverter;
import com.motiveschina.erp.application.model.dto.PurchaseRequestDto;
import com.motiveschina.erp.application.model.dto.PurchaseRequestItemDto;
import com.motiveschina.erp.application.model.query.PurchaseRequestQuery;
import com.motiveschina.erp.application.manager.MaterialCalculator;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequest;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequestItemRepository;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequestRepository;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequestStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import org.apache.commons.lang3.StringUtils;

@Service
@RequiredArgsConstructor
public class PurchaseRequestService {

    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final StyleRepository styleRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final PurchaseRequestItemRepository purchaseRequestItemRepository;
    private final MaterialCalculator materialCalculator;
    private final FactoryRepository factoryRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    private final PurchaseRequestConverter purchaseRequestConverter;

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequestDto save(PurchaseRequestDto dto) {
        var request = Optional.ofNullable(dto.getId()).map(purchaseRequestRepository::require).orElseGet(PurchaseRequest::new);
        AssertionUtils.must(request.getStatus() == null || request.getStatus() == PurchaseRequestStatus.DRAFT, "非草稿不可编辑");

        request.setCustomer(customerRepository.require(dto.getCustomerId()));
        request.setStyle(Optional.ofNullable(dto.getStyleId()).map(styleRepository::require).orElse(null));
        request.setCategory(dto.getCategory());
        request.setRemark(dto.getRemark());
        request.setPlanFactory(Optional.ofNullable(dto.getPlanFactoryId()).map(factoryRepository::require).orElse(null));
        request.setPlanEmlHead(Optional.ofNullable(dto.getPlanEmlHeadId()).map(sasNptsEmlHeadRepository::require).orElse(null));

        if (request.isNew()) {
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_REQUEST));
            request.setStatus(PurchaseRequestStatus.DRAFT);
        }

        return purchaseRequestConverter.toDto(purchaseRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public Page<PurchaseRequestDto> query(PurchaseRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseRequest.class)
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(PurchaseRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(PurchaseRequest.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(PurchaseRequest.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(PurchaseSchedule.class);
                sub.select(subRoot.get("purchaseRequest").get("id"));
                sub.where(b.like(subRoot.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return root.get("id").in(sub);
            })
            .getSpec();
        return purchaseRequestRepository.findAll(spec, pageable).map(purchaseRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var request = purchaseRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == PurchaseRequestStatus.DRAFT, "非草稿不可删除");
        purchaseRequestRepository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequestDto submit(Long id) {
        var request = purchaseRequestRepository.require(id);
        AssertionUtils.must(!request.getItems().isEmpty(), "采购单不能为空，请添加物料明细");

        for (var item : request.getItems()) {
            AssertionUtils.must(item.getMaterial().getCategory() == request.getCategory(), "物料明细中的物料类型与采购单类型不匹配：" + item.getMaterial().getSupplierArticle() + " - " + item.getMaterial().getInvoiceName());
        }

        request.setStatus(PurchaseRequestStatus.EFFECTIVE);
        purchaseRequestRepository.save(request);

        materialCalculator.calculatePurchaseDemand(request);
        return purchaseRequestConverter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequestDto revoke(Long id) {
        var request = purchaseRequestRepository.require(id);
        request.setStatus(PurchaseRequestStatus.DRAFT);
        purchaseRequestRepository.save(request);

        materialCalculator.removePurchaseDemand(request);
        return purchaseRequestConverter.toDto(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequestItemDto saveItem(Long requestId, PurchaseRequestItemDto dto) {
        var request = purchaseRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == PurchaseRequestStatus.DRAFT, "非草稿不可编辑明细");

        var item = Optional.ofNullable(dto.getId())
            .flatMap(request::findItem)
            .orElseGet(request::createNewItem);

        MaterialCategory category = request.getCategory();
        Material material = materialRepository.require(dto.getMaterialId());
        AssertionUtils.must(material.getCategory() == category, "物料类型不匹配");

        item.setCategory(category);
        item.setMaterial(material);
        item.setQuantity(dto.getQuantity());
        item.setRemark(dto.getRemark());
        item.setSupplier(material.getSupplier());

        purchaseRequestItemRepository.save(item);
        purchaseRequestRepository.save(request);
        return purchaseRequestConverter.toItemDto(item);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long requestId, Long itemId) {
        var request = purchaseRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == PurchaseRequestStatus.DRAFT, "非草稿不可删除明细");
        var removed = request.removeItems(java.util.List.of(itemId));
        purchaseRequestRepository.save(request);
        purchaseRequestItemRepository.deleteAll(removed);
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseRequestDto> getById(Long id) {
        return purchaseRequestRepository.findById(id).map(purchaseRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseRequestDto> getByNo(OrderNo no) {
        return purchaseRequestRepository.findByNo(no).map(purchaseRequestConverter::toDto);
    }
}
