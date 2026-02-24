package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.CusExpRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestGoodDto;
import com.motiveschina.erp.application.model.query.CusExpRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.customs.export.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.stream.Collectors.toMap;

@Service
@RequiredArgsConstructor
public class CusExpRequestService {

    private final CusExpRequestRepository cusExpRequestRepository;
    private final CusExpRequestGoodRepository cusExpRequestGoodRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final CusExpRequestConverter cusExpRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;

    @Transactional(readOnly = true)
    public Page<CusExpRequestDto> query(CusExpRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(CusExpRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(CusExpRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get(CusExpRequest.Fields.company).get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(CusExpRequest.Fields.status), query.getStatus()))
            .getSpec();
        var page = cusExpRequestRepository.findAll(spec, pageable);
        return page.map(cusExpRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpRequestDto save(CusExpRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(cusExpRequestRepository::require)
            .orElseGet(CusExpRequest::new);

        if (!request.isNew()) {
            AssertionUtils.must(request.getStatus() == CusExpRequestStatus.DRAFT, "仅草稿可保存修改");
        }

        if (request.isNew()) {
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_EXPORT_REQUEST));
            if (dto.getCompanyId() != null) {
                request.setCompany(companyRepository.require(dto.getCompanyId()));
            }
        } else {
            if (dto.getCompanyId() != null) {
                request.setCompany(companyRepository.require(dto.getCompanyId()));
            } else {
                request.setCompany(null);
            }
        }

        request.setExchangeRate(dto.getExchangeRate());
        request.setCurrency(dto.getCurrency());
        request.setCusExpDecId(dto.getCusExpDecId());
        if (dto.getInvoiceNos() != null) {
            request.setInvoiceNos(new ArrayList<>(dto.getInvoiceNos()));
        } else {
            request.setInvoiceNos(new ArrayList<>());
        }

        request.getGoods().clear();
        if (CollectionUtils.isNotEmpty(dto.getGoods())) {
            int seq = 0;
            for (CusExpRequestGoodDto gd : dto.getGoods()) {
                var good = new CusExpRequestGood();
                good.setCusExpRequest(request);
                good.setElementSeq(seq++);
                good.setBulkShipmentId(gd.getBulkShipmentId());
                good.setCustomer(gd.getCustomerId() != null ? customerRepository.require(gd.getCustomerId()) : null);
                good.setCustomsCompany(gd.getCustomsCompany());
                good.setDomesticSource(gd.getDomesticSource());
                good.setWarehouseNo(gd.getWarehouseNo());
                good.setFactory(gd.getFactoryId() != null ? factoryRepository.require(gd.getFactoryId()) : null);
                good.setRollOrBoxNo(gd.getRollOrBoxNo());
                good.setCustomsQuantity(gd.getCustomsQuantity());
                good.setPackingMethod(gd.getPackingMethod());
                good.setBoxCount(gd.getBoxCount());
                good.setNetWeight(gd.getNetWeight());
                good.setGrossWeight(gd.getGrossWeight());
                good.setTotalVolume(gd.getTotalVolume());
                good.setUnit(gd.getUnit());
                good.setHsCode(gd.getHsCode());
                good.setCustomsProductName(gd.getCustomsProductName());
                good.setEnglishProductName(gd.getEnglishProductName());
                good.setPurchaseMethod(gd.getPurchaseMethod());
                good.setPaymentMethod(gd.getPaymentMethod());
                good.setExportUnitPrice(gd.getExportUnitPrice());
                good.setExportTotalAmount(gd.getExportTotalAmount());
                good.setExportRebateRate(gd.getExportRebateRate());
                good.setEnglishUnit(gd.getEnglishUnit());
                good.setExportUsdUnitPrice(gd.getExportUsdUnitPrice());
                good.setExportUsdAmount(gd.getExportUsdAmount());
                good.setRemark(gd.getRemark());
                request.getGoods().add(good);
            }
        }
        return cusExpRequestConverter.toDto(cusExpRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var request = cusExpRequestRepository.require(id);
        AssertionUtils.must(request.canDelete(), "仅草稿可删除");
        var bulkShipmentIds = request.getGoods().stream().map(CusExpRequestGood::getBulkShipmentId).toList();
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);
        bulkShipments.forEach(bulkShipment -> bulkShipment.setCusExpRequestId(null));
        bulkShipmentRepository.saveAll(bulkShipments);
        cusExpRequestRepository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpRequestDto submit(Long requestId) {
        var request = cusExpRequestRepository.require(requestId);
        request.submit();
        return cusExpRequestConverter.toDto(cusExpRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpRequestDto revoke(Long requestId) {
        var request = cusExpRequestRepository.require(requestId);
        request.revoke();
        return cusExpRequestConverter.toDto(cusExpRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpRequestDto addBulks(Long requestId, List<Long> bulkShipmentIds) {
        var request = cusExpRequestRepository.require(requestId);
        var existingGoods = cusExpRequestGoodRepository.findByCusExpRequestId(requestId);
        AtomicInteger nextSeq = new AtomicInteger(existingGoods.stream()
            .mapToInt(g -> g.getElementSeq() != null ? g.getElementSeq() : 0)
            .max()
            .orElse(-1) + 1);
        var ships = bulkShipmentRepository.findAllById(bulkShipmentIds);
        boolean anyBoundToOther = ships.stream()
            .anyMatch(ship -> ship.getCusExpRequestId() != null && !ship.getCusExpRequestId().equals(requestId));
        AssertionUtils.must(!anyBoundToOther, "所选走货计划中已有被其他报关委托添加的，不可重复添加");
        ships.forEach(ship -> {
            var order = ship.getBulkOrder();
            var good = new CusExpRequestGood();
            good.setCusExpRequest(request);
            good.setBulkShipmentId(ship.getId());
            good.setElementSeq(nextSeq.getAndIncrement());
            good.setCustomer(ship.getCustomer());
            good.setFactory(ship.getFactory());
            good.setCustomsQuantity(ship.getQuantity() != null ? BigDecimal.valueOf(ship.getQuantity()) : null);
            good.setNetWeight(ship.getTotalNetWeight());
            good.setGrossWeight(ship.getTotalGrossWeight());
            good.setTotalVolume(ship.getTotalVolume());
            good.setBoxCount(ship.getCartonQuantity());
            good.setPackingMethod(ship.getPacking());
            good.setPaymentMethod(ship.getPaymentMethod());
            good.setExportTotalAmount(ship.getTotalAmount());
            good.setUnit(order != null ? order.getUnit() : null);
            good.setCustomsProductName(order != null ? order.getProductName() : null);
            good.setExportUnitPrice(order != null ? order.getUnitPrice() : null);
            ship.setCusExpRequestId(requestId);
            request.getGoods().add(good);
        });
        bulkShipmentRepository.saveAll(ships);
        updateRequestInvoiceNos(request);
        return cusExpRequestConverter.toDto(cusExpRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpRequestDto removeBulk(Long requestId, Long bulkShipmentId) {
        var request = cusExpRequestRepository.require(requestId);
        request.getGoods().removeIf(g -> bulkShipmentId.equals(g.getBulkShipmentId()));
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.setCusExpRequestId(null);
        bulkShipmentRepository.save(bulkShipment);
        updateRequestInvoiceNos(request);
        return cusExpRequestConverter.toDto(cusExpRequestRepository.save(request));
    }

    /**
     * 根据当前关联的走货计划汇总更新报关委托的发票号
     */
    private void updateRequestInvoiceNos(CusExpRequest request) {
        var bulkIds = request.getGoods().stream()
            .map(CusExpRequestGood::getBulkShipmentId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (bulkIds.isEmpty()) {
            request.updateInvoiceNosFromBulks(null);
            return;
        }
        var bulks = bulkShipmentRepository.findAllById(bulkIds);
        request.updateInvoiceNosFromBulks(bulks.stream());
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulks(Long requestId) {
        var goodsWithBulk = cusExpRequestGoodRepository.findByCusExpRequestIdAndBulkShipmentIdNotNull(requestId);
        var orderedIds = goodsWithBulk.stream()
            .map(CusExpRequestGood::getBulkShipmentId)
            .filter(Objects::nonNull)
            .toList();
        if (orderedIds.isEmpty()) return List.of();
        var byId = bulkShipmentRepository.findAllById(orderedIds).stream().collect(toMap(BulkShipment::getId, b -> b));
        return orderedIds.stream().distinct().map(byId::get).filter(Objects::nonNull).map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long requestId) {
        var alreadyIds = cusExpRequestGoodRepository.findByCusExpRequestIdAndBulkShipmentIdNotNull(requestId).stream()
            .map(CusExpRequestGood::getBulkShipmentId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        var allRequested = bulkShipmentRepository.findByStatus(BulkShipmentStatus.REQUESTED);
        // 走货计划只能被一个报关委托添加：仅展示未关联任何委托，或已关联本报关委托的
        var available = allRequested.stream()
            .filter(b -> b.getCusExpRequestId() == null || requestId.equals(b.getCusExpRequestId()));
        if (alreadyIds.isEmpty()) {
            return available.map(bulkShipmentConverter::toDto).toList();
        }
        var excludeSet = new HashSet<>(alreadyIds);
        return available.filter(b -> !excludeSet.contains(b.getId())).map(bulkShipmentConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<CusExpRequestDto> getById(Long id) {
        return cusExpRequestRepository.findById(id).map(cusExpRequestConverter::toDto);
    }
}
