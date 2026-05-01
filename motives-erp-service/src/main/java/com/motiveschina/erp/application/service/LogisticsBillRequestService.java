package com.motiveschina.erp.application.service;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import com.motiveschina.erp.application.converter.LogisticsBillRequestConverter;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemIDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemImportDto;
import com.motiveschina.erp.application.model.query.LogisticsBillRequestQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequest;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestItem;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestItemStatus;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogisticsBillRequestService {

    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final ForwarderRepository forwarderRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final DingDeptRepository dingDeptRepository;
    private final LogisticsBillRequestConverter converter;

    @Transactional(readOnly = true)
    public Page<LogisticsBillRequestDto> query(LogisticsBillRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(LogisticsBillRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(LogisticsBillRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(query.getForwarderId() != null, (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.forwarder).get("id"), query.getForwarderId()))
            .and(query.getFeeType() != null, (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.feeType), query.getFeeType()))
            .and(query.getPayeeType() != null, (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.payeeType), query.getPayeeType()))
            .and(query.getAdvancePayment() != null, (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.advancePayment), query.getAdvancePayment()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getCurrency()), (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.currency), query.getCurrency()))
            .and(StringUtils.isNotBlank(query.getPaymentStatus()), (root, q, b) -> b.equal(root.get(LogisticsBillRequest.Fields.paymentStatus), query.getPaymentStatus()))
            .getSpec();
        return logisticsBillRequestRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto save(LogisticsBillRequestDto dto) {
        var bill = Optional.ofNullable(dto.getId())
            .map(logisticsBillRequestRepository::require)
            .orElseGet(LogisticsBillRequest::new);

        AssertionUtils.must(bill.getStatus() == null || bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "已提交不允许修改");

        bill.setFeeType(dto.getFeeType());
        bill.setForwarder(Optional.ofNullable(dto.getForwarderId()).map(forwarderRepository::require).orElse(null));
        bill.setAdvancePayment(dto.getAdvancePayment());
        bill.setRemark(dto.getRemark());
        bill.setPayeeType(dto.getPayeeType());
        bill.setCurrency(dto.getCurrency());

        if (bill.isNew()) {
            bill.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_LOGISTICS_BILL_ORDER));
            bill.setStatus(LogisticsBillRequestStatus.DRAFT);
        }

        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto saveLogisticsBill(Long logisticsBillRequestId, LogisticsBillRequestItemDto itemDto) {
        var bill = logisticsBillRequestRepository.require(logisticsBillRequestId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿中可维护明细");

        var item = bill.findLogisticsBill(itemDto.getId());
        AssertionUtils.must(item.getStatus() == LogisticsBillRequestItemStatus.UNCONFIRMED, "已确认明细不允许修改");

        item.setDeptId(itemDto.getDeptId());
        item.setCustomer(Optional.ofNullable(itemDto.getCustomerId()).map(customerRepository::require).orElse(null));
        item.setForwarder(Optional.ofNullable(itemDto.getForwarderId()).map(forwarderRepository::require).orElse(null));
        item.setWaybillNo(itemDto.getWaybillNo());
        item.setSendDate(itemDto.getSendDate());
        item.setOrigin(itemDto.getOrigin());
        item.setDestination(itemDto.getDestination());
        item.setSender(itemDto.getSender());
        item.setReceiver(itemDto.getReceiver());
        item.setChargeWeight(itemDto.getChargeWeight());
        item.setActualWeight(itemDto.getActualWeight());
        item.setVolume(itemDto.getVolume());
        item.setQuantity(itemDto.getQuantity());
        item.setFeeType(itemDto.getFeeType());
        item.setHandler(itemDto.getHandler());
        item.setAccountNo(itemDto.getAccountNo());
        item.setProductName(itemDto.getProductName());
        item.setSenderReference(itemDto.getSenderReference());
        item.setSenderCompany(itemDto.getSenderCompany());
        item.setReceiverCompany(itemDto.getReceiverCompany());
        item.setFreightAmount(itemDto.getFreightAmount());
        item.setRemoteFee(itemDto.getRemoteFee());
        item.setOversizeFee(itemDto.getOversizeFee());
        item.setOtherFee(itemDto.getOtherFee());
        item.setSettleAmount(itemDto.getSettleAmount());

        bill.recalcTotalAmount();
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto removeLogisticsBill(Long logisticsBillRequestId, Long itemId) {
        var bill = logisticsBillRequestRepository.require(logisticsBillRequestId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿中可删除明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must(item.getStatus() == LogisticsBillRequestItemStatus.UNCONFIRMED, "已确认明细不允许删除");
        bill.getItems().remove(item);
        bill.recalcTotalAmount();
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bill = logisticsBillRequestRepository.require(id);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "已提交不允许删除");
        AssertionUtils.must(bill.getItems() == null || bill.getItems().isEmpty(), "存在关联物流明细，不允许删除");
        logisticsBillRequestRepository.delete(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto submit(Long id) {
        var bill = logisticsBillRequestRepository.require(id);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿可提交");
        boolean allConfirmed = bill.getItems() == null || bill.getItems().stream()
            .allMatch(i -> i.getStatus() == LogisticsBillRequestItemStatus.CONFIRMED);
        AssertionUtils.must(allConfirmed, "所有账单明细全部确认后才能提交账单");
        AssertionUtils.must(bill.isAllDeptsBound(), "请为所有部门设置付款方公司");
        bill.setStatus(LogisticsBillRequestStatus.SUBMITTED);
        if (bill.getItems() != null) {
            bill.getItems().forEach(item -> item.setStatus(LogisticsBillRequestItemStatus.CONFIRMED));
        }
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto submitLogisticsBill(Long billId, Long itemId) {
        var bill = logisticsBillRequestRepository.require(billId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿中可提交明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must(item.getDeptId() != null, "部门必填");
        AssertionUtils.must(item.getCustomer() != null, "客户必填");
        AssertionUtils.must(item.getStatus() == LogisticsBillRequestItemStatus.UNCONFIRMED, "只有未确认明细可提交");
        item.setStatus(LogisticsBillRequestItemStatus.CONFIRMED);
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto revokeLogisticsBill(Long billId, Long itemId) {
        var bill = logisticsBillRequestRepository.require(billId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿中可撤回明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must(item.getStatus() == LogisticsBillRequestItemStatus.CONFIRMED, "只有已确认明细可撤回");
        item.setStatus(LogisticsBillRequestItemStatus.UNCONFIRMED);
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(readOnly = true)
    public Optional<LogisticsBillRequestDto> getById(Long id) {
        return logisticsBillRequestRepository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestItemIDto importLogisticsBills(Long logisticsBillRequestId, InputStream inputStream, String filename, long fileSize) throws Exception {
        if (fileSize <= 0) {
            return new LogisticsBillRequestItemIDto(false, "文件不能为空", 0, 0);
        }
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return new LogisticsBillRequestItemIDto(false, "只支持Excel文件(.xlsx或.xls)", 0, 0);
        }
        var bill = logisticsBillRequestRepository.require(logisticsBillRequestId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿中可导入明细");

        var params = new ImportParams();
        params.setHeadRows(1);
        List<LogisticsBillRequestItemImportDto> rows = ExcelImportUtil.importExcel(inputStream, LogisticsBillRequestItemImportDto.class, params);
        if (rows == null || rows.isEmpty()) {
            return new LogisticsBillRequestItemIDto(true, "导入成功，无数据", 0, 0);
        }

        int successCount = 0;
        int failCount = 0;
        for (LogisticsBillRequestItemImportDto row : rows) {
            if (row == null || isImportRowBlank(row)) {
                continue;
            }
            if (row.getBusinessDate() == null || row.getBusinessDate().isBlank()) {
                failCount++;
                continue;
            }
            var item = new LogisticsBillRequestItem();
            item.setLogisticsBillRequest(bill);
            item.setForwarder(bill.getForwarder());

            item.setFeeType(row.getFeeType());
            item.setAccountNo(row.getAccountNo());
            item.setProductName(row.getProductName());
            item.setWaybillNo(row.getWaybillNo());
            item.setHandler(row.getHandler());
            item.setSendDate(row.getBusinessDate());
            item.setSender(row.getSender());
            item.setOrigin(row.getOrigin());
            item.setSenderReference(row.getSenderReference());
            item.setSenderCompany(row.getSenderCompany());
            item.setReceiver(row.getReceiver());
            item.setDestination(row.getDestination());
            item.setReceiverCompany(row.getReceiverCompany());
            item.setChargeWeight(row.getChargeWeight());
            item.setActualWeight(row.getActualWeight());
            item.setVolume(row.getVolume());
            item.setQuantity(row.getQuantity());
            item.setFreightAmount(row.getFreightAmount());
            item.setRemoteFee(row.getRemoteFee());
            item.setOversizeFee(row.getOversizeFee());
            item.setOtherFee(row.getOtherFee());
            item.setSettleAmount(row.getSettleAmount());

            item.setStatus(LogisticsBillRequestItemStatus.UNCONFIRMED);
            bill.getItems().add(item);
            successCount++;
        }

        if (successCount == 0) {
            String msg = failCount > 0 ? "无有效数据：业务日期不能为空或需要转为文本格式" : "导入成功，无数据";
            return new LogisticsBillRequestItemIDto(failCount == 0, msg, 0, failCount);
        }
        bill.recalcTotalAmount();
        bill.recalcEntries();
        recalcDepts(bill);
        logisticsBillRequestRepository.save(bill);

        String msg = failCount > 0 ? "部分行未导入：业务日期不能为空或需要转为文本格式" : "导入成功";
        return new LogisticsBillRequestItemIDto(true, msg, successCount, failCount);
    }

    private void recalcDepts(LogisticsBillRequest bill) {
        Map<Long, String> deptNameMap = dingDeptRepository.findAll().stream()
            .collect(Collectors.toMap(
                d -> d.getDeptId(),
                d -> d.getName(),
                (a, b) -> a
            ));
        bill.recalcDepts(deptNameMap);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsBillRequestDto saveDeptCompany(Long billId, Long deptId, Long companyId) {
        var bill = logisticsBillRequestRepository.require(billId);
        AssertionUtils.must(bill.getStatus() == LogisticsBillRequestStatus.DRAFT, "只有草稿可编辑");

        var deptOpt = bill.getDepts().stream()
            .filter(d -> deptId.equals(d.getDeptId()))
            .findFirst();
        AssertionUtils.must(deptOpt.isPresent(), "部门不存在");

        var dept = deptOpt.get();
        if (companyId != null) {
            var company = companyRepository.require(companyId);
            dept.setCompany(company);
        } else {
            dept.setCompany(null);
        }

        logisticsBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    private static boolean isImportRowBlank(LogisticsBillRequestItemImportDto row) {
        return (row.getWaybillNo() == null || row.getWaybillNo().isBlank())
            && row.getSettleAmount() == null;
    }
}
