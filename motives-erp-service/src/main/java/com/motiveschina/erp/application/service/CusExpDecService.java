package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.CusExpDecConverter;
import com.motiveschina.erp.application.converter.CusExpRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CusExpDecDto;
import com.motiveschina.erp.application.model.dto.CusExpDecFeeDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.query.CusExpDecQuery;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.application.service.manager.CustomsManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.customs.export.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CusExpDecService {

    private final CusExpDecRepository cusExpDecRepository;
    private final CusExpDecConverter cusExpDecConverter;
    private final CusExpRequestRepository cusExpRequestRepository;
    private final CusExpRequestConverter cusExpRequestConverter;
    private final CusExpRequestGoodRepository cusExpRequestGoodRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final CompanyRepository companyRepository;
    private final CustomsManager customsManager;
    private final FileManager fileManager;
    private final ExchangeRateProvider exchangeRateProvider;

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto create(Long companyId) {
        var dec = new CusExpDec();
        dec.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_EXPORT_DEC));
        dec.setCompany(companyId != null ? companyRepository.require(companyId) : null);
        return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto save(CusExpDecDto dto) {
        var dec = Optional.ofNullable(dto.getId()).map(cusExpDecRepository::require).orElseGet(CusExpDec::new);
        if (dec.isNew()) {
            dec.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_EXPORT_DEC));
        } else {
            AssertionUtils.must(dec.getStatus() == CusExpDecStatus.DRAFT, "已生效的报关单不允许修改");
        }
        if (dto.getCompanyId() != null) {
            dec.setCompany(companyRepository.require(dto.getCompanyId()));
        } else {
            dec.setCompany(null);
        }
        dec.setCurrency(dto.getCurrency());
        if (dec.isNew() && dto.getExchangeRate() == null && StringUtils.isNotBlank(dto.getCurrency())
            && !SystemConstants.CURRENCY_USD.equals(dto.getCurrency())) {
            dec.setExchangeRate(exchangeRateProvider.find(YearMonth.now(), dto.getCurrency()).orElse(null));
        } else {
            dec.setExchangeRate(dto.getExchangeRate());
        }
        dec.setTotalAmount(dto.getTotalAmount());
        dec.setRemark(dto.getRemark());
        return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto submit(Long id) {
        var dec = cusExpDecRepository.require(id);
        dec.submit();
        return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto revoke(Long id) {
        var dec = cusExpDecRepository.require(id);
        dec.revoke();
        return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var dec = cusExpDecRepository.require(id);
        AssertionUtils.must(dec.canDelete(), "只有草稿状态的报关单可以删除");
        onDecDetached(id);
        customsManager.updateBulkShipmentsByCusExpDecId(id);
        cusExpDecRepository.delete(dec);
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto updateFees(Long decId, List<CusExpDecFeeDto> feeDtos) {
        var dec = cusExpDecRepository.require(decId);
        AssertionUtils.must(dec.getStatus() == CusExpDecStatus.DRAFT, "只有草稿状态可维护费用");
        if (CollectionUtils.isEmpty(feeDtos)) {
            dec.getFees().clear();
            return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
        }
        var existingMap = dec.getFees().stream()
            .filter(f -> f.getId() != null)
            .collect(Collectors.toMap(CusExpDecFee::getId, f -> f, (a, b) -> a));
        dec.getFees().clear();
        for (var dto : feeDtos) {
            var fee = dto.getId() != null ? existingMap.get(dto.getId()) : null;
            if (fee == null) {
                fee = new CusExpDecFee();
                fee.setCusExpDec(dec);
            }
            fee.setFeeType(dto.getFeeType());
            fee.setExpectedAmount(dto.getExpectedAmount());
            fee.setActualAmount(dto.getActualAmount());
            fee.setRemark(dto.getRemark());
            dec.getFees().add(fee);
        }
        return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto addCusExpRequests(Long decId, List<Long> requestIds) {
        var dec = cusExpDecRepository.require(decId);
        AssertionUtils.must(dec.getStatus() == CusExpDecStatus.DRAFT, "只有草稿状态可添加报关委托");
        if (CollectionUtils.isEmpty(requestIds)) {
            return cusExpDecConverter.toDto(cusExpDecRepository.require(decId));
        }
        var requests = cusExpRequestRepository.findAllById(requestIds);
        var validRequests = requests.stream()
            .filter(Objects::nonNull)
            .filter(request -> CusExpRequestStatus.EFFECTIVE.equals(request.getStatus()))
            .filter(request -> !Objects.equals(request.getCusExpDecId(), decId))
            .peek(request -> request.setCusExpDecId(decId))
            .toList();
        if (!validRequests.isEmpty()) {
            cusExpRequestRepository.saveAll(validRequests);
            customsManager.updateBulkShipmentsByCusExpRequests(validRequests, decId);
        }
        recalcDecAggregation(decId);
        return cusExpDecConverter.toDto(cusExpDecRepository.require(decId));
    }

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto removeCusExpRequests(Long decId, List<Long> requestIds) {
        if (CollectionUtils.isEmpty(requestIds)) {
            return cusExpDecConverter.toDto(cusExpDecRepository.require(decId));
        }
        List<CusExpRequest> requests = cusExpRequestRepository.findAllById(requestIds);

        List<CusExpRequest> validRequests = requests.stream()
            .filter(Objects::nonNull)
            .filter(request -> Objects.equals(request.getCusExpDecId(), decId))
            .peek(request -> request.setCusExpDecId(null))
            .toList();
        if (!validRequests.isEmpty()) {
            cusExpRequestRepository.saveAll(validRequests);
            customsManager.updateBulkShipmentsByCusExpRequests(validRequests, null);
        }
        recalcDecAggregation(decId);
        return cusExpDecConverter.toDto(cusExpDecRepository.require(decId));
    }

    private void recalcDecAggregation(Long decId) {
        var dec = cusExpDecRepository.require(decId);
        var requests = cusExpRequestRepository.findByCusExpDecId(decId);
        if (requests.isEmpty()) {
            dec.setTotalQuantity(0);
            dec.setTotalNetWeight(BigDecimal.ZERO);
            dec.setTotalGrossWeight(BigDecimal.ZERO);
            dec.setTotalBoxes(0);
            dec.setTotalValue(BigDecimal.ZERO);
            dec.setInvoiceNos(new ArrayList<>());
        } else {
            var requestIds = requests.stream().map(CusExpRequest::getId).filter(Objects::nonNull).toList();
            var goods = cusExpRequestGoodRepository.findByCusExpRequestIdIn(requestIds);
            var totalQuantity = goods.stream()
                .map(CusExpRequestGood::getCustomsQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .intValue();
            var totalNetWeight = goods.stream()
                .map(CusExpRequestGood::getNetWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var totalGrossWeight = goods.stream()
                .map(CusExpRequestGood::getGrossWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var totalBoxes = goods.stream()
                .map(CusExpRequestGood::getBoxCount)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
            var totalValue = goods.stream()
                .map(CusExpRequestGood::getExportTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var invoiceNos = requests.stream()
                .map(CusExpRequest::getInvoiceNos)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .toList();
            dec.setTotalQuantity(totalQuantity);
            dec.setTotalNetWeight(totalNetWeight);
            dec.setTotalGrossWeight(totalGrossWeight);
            dec.setTotalBoxes(totalBoxes);
            dec.setTotalValue(totalValue);
            dec.setInvoiceNos(new ArrayList<>(invoiceNos));
        }
        cusExpDecRepository.save(dec);
    }

    private void onDecDetached(Long decId) {
        List<CusExpRequest> requests = cusExpRequestRepository.findByCusExpDecId(decId);
        if (CollectionUtils.isNotEmpty(requests)) {
            requests.forEach(req -> req.setCusExpDecId(null));
            cusExpRequestRepository.saveAll(requests);
        }
    }

    /** 文档类型：箱单、发票、合同、报关单 */
    public static final String DOC_TYPE_PACKING_LIST = "PACKING_LIST";
    public static final String DOC_TYPE_INVOICE = "INVOICE";
    public static final String DOC_TYPE_CONTRACT = "CONTRACT";
    public static final String DOC_TYPE_CUSTOMS_FORM = "CUSTOMS_FORM";

    @Transactional(rollbackFor = Exception.class)
    public CusExpDecDto saveDocument(Long decId, String docType, String htmlContent) {
        var dec = cusExpDecRepository.require(decId);
        var noStr = dec.getNo() != null ? dec.getNo().toString() : String.valueOf(dec.getId());
        var directory = "/customs/export/dec";
        String fileName;
        switch (docType) {
            case DOC_TYPE_PACKING_LIST -> fileName = "箱单-" + noStr + ".html";
            case DOC_TYPE_INVOICE -> fileName = "发票-" + noStr + ".html";
            case DOC_TYPE_CONTRACT -> fileName = "合同-" + noStr + ".html";
            case DOC_TYPE_CUSTOMS_FORM -> fileName = "报关单-" + noStr + ".html";
            default -> throw new IllegalArgumentException("不支持的文档类型: " + docType);
        }
        try {
            var sysFile = fileManager.createFile(directory, fileName, htmlContent.getBytes(StandardCharsets.UTF_8));
            switch (docType) {
                case DOC_TYPE_PACKING_LIST -> dec.setPackingListFile(sysFile);
                case DOC_TYPE_INVOICE -> dec.setInvoiceFile(sysFile);
                case DOC_TYPE_CONTRACT -> dec.setContractFile(sysFile);
                case DOC_TYPE_CUSTOMS_FORM -> dec.setCustomsFormFile(sysFile);
                default -> { }
            }
            return cusExpDecConverter.toDto(cusExpDecRepository.save(dec));
        } catch (Exception e) {
            throw BusinessException.of("保存报关单文档失败: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Optional<CusExpDecDto> getById(Long id) {
        return cusExpDecRepository.findById(id).map(cusExpDecConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<CusExpDecDto> query(CusExpDecQuery query, Pageable pageable) {
        var spec = Specifications.query(CusExpDec.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCompanyId()), (root, q, b) -> b.equal(root.get("company").get("id"), query.getCompanyId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .getSpec();
        return cusExpDecRepository.findAll(spec, pageable).map(cusExpDecConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<CusExpRequestDto> listBoundCusExpRequests(Long decId) {
        return cusExpRequestRepository.findByCusExpDecId(decId).stream()
            .map(cusExpRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CusExpRequestDto> listAvailableCusExpRequests(Long decId) {
        return cusExpRequestRepository.findAvailableForCusExpDec().stream()
            .map(cusExpRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long decId) {
        var requests = cusExpRequestRepository.findByCusExpDecId(decId);
        if (requests.isEmpty()) {
            return List.of();
        }
        var requestIds = requests.stream()
            .map(CusExpRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        if (requestIds.isEmpty()) {
            return List.of();
        }
        var goods = cusExpRequestGoodRepository.findByCusExpRequestIdInAndBulkShipmentIdNotNull(requestIds);
        var bulkIdToRequestNo = new HashMap<Long, String>();
        for (var g : goods) {
            if (g.getBulkShipmentId() != null && g.getCusExpRequest() != null) {
                bulkIdToRequestNo.put(g.getBulkShipmentId(), String.valueOf(g.getCusExpRequest().getNo()));
            }
        }
        var bulkIds = goods.stream()
            .map(CusExpRequestGood::getBulkShipmentId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (bulkIds.isEmpty()) {
            return List.of();
        }
        var shipments = bulkShipmentRepository.findAllById(bulkIds);
        return shipments.stream()
            .map(bulkShipmentConverter::toDto)
            .peek(dto -> dto.setCusExpRequestNo(bulkIdToRequestNo.get(dto.getId())))
            .collect(Collectors.toList());
    }
}
