package com.motiveschina.erp.application.service;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import com.motiveschina.erp.application.converter.ShareBillRequestConverter;
import com.motiveschina.erp.application.model.dto.ShareBillRequestDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillIDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillImportDto;
import com.motiveschina.erp.application.model.query.ShareBillRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.financial.ShareBillRequest;
import com.motiveschina.erp.domain.financial.ShareBillRequestRepository;
import com.motiveschina.erp.domain.financial.ShareBillRequestStatus;
import com.motiveschina.erp.domain.financial.ShareLogisticsBill;
import com.motiveschina.erp.domain.financial.ShareLogisticsBillStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShareBillRequestService {

    private final ShareBillRequestRepository shareBillRequestRepository;
    private final CompanyRepository companyRepository;
    private final ForwarderRepository forwarderRepository;
    private final CustomerRepository customerRepository;
    private final ShareBillRequestConverter converter;

    @Transactional(readOnly = true)
    public Page<ShareBillRequestDto> query(ShareBillRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(ShareBillRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ShareBillRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(query.getCompanyId() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.company).get("id"), query.getCompanyId()))
            .and(query.getForwarderId() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.forwarder).get("id"), query.getForwarderId()))
            .and(query.getFeeType() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.feeType), query.getFeeType()))
            .and(query.getPayeeType() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.payeeType), query.getPayeeType()))
            .and(query.getAdvancePayment() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.advancePayment), query.getAdvancePayment()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(ShareBillRequest.Fields.status), query.getStatus()))
            .getSpec();
        return shareBillRequestRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }
    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto save(ShareBillRequestDto dto) {
        var bill = Optional.ofNullable(dto.getId())
            .map(shareBillRequestRepository::require)
            .orElseGet(ShareBillRequest::new);

        AssertionUtils.must(bill.getStatus() == null || bill.getStatus() == ShareBillRequestStatus.DRAFT, "已提交不允许修改");

        bill.setFeeType(dto.getFeeType());
        bill.setCompany(Optional.ofNullable(dto.getCompanyId()).map(companyRepository::require).orElse(null));
        bill.setForwarder(Optional.ofNullable(dto.getForwarderId()).map(forwarderRepository::require).orElse(null));
        bill.setAdvancePayment(dto.getAdvancePayment());
        bill.setRemark(dto.getRemark());
        bill.setPayeeType(dto.getPayeeType());

        if (bill.isNew()) {
            bill.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHARE_BILL_REQUEST));
            bill.setStatus(ShareBillRequestStatus.DRAFT);
        }

        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto saveLogisticsBill(Long shareBillRequestId, ShareLogisticsBillDto itemDto) {
        var bill = shareBillRequestRepository.require(shareBillRequestId);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿中可维护明细");

        var item = bill.findLogisticsBill(itemDto.getId());
        AssertionUtils.must(item.getStatus() == ShareLogisticsBillStatus.UNCONFIRMED, "已确认明细不允许修改");

        item.setDeptId(itemDto.getDeptId());
        item.setCustomer(Optional.ofNullable(itemDto.getCustomerId()).map(customerRepository::require).orElse(null));
        item.setWaybillNo(itemDto.getWaybillNo());
        item.setBusinessDate(itemDto.getBusinessDate());
        item.setOrigin(itemDto.getOrigin());
        item.setDestination(itemDto.getDestination());
        item.setSender(itemDto.getSender());
        item.setReceiver(itemDto.getReceiver());
        item.setChargeWeight(itemDto.getChargeWeight());
        item.setActualWeight(itemDto.getActualWeight());
        item.setVolume(itemDto.getVolume());
        item.setQuantity(itemDto.getQuantity());
        item.setFeeType(itemDto.getFeeType());
        item.setOriginalAmount(itemDto.getOriginalAmount());
        item.setDiscountAmount(itemDto.getDiscountAmount());
        item.setSettleAmount(itemDto.getSettleAmount());

        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto removeLogisticsBill(Long shareBillRequestId, Long itemId) {
        var bill = shareBillRequestRepository.require(shareBillRequestId);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿中可删除明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must( item.getStatus() == ShareLogisticsBillStatus.UNCONFIRMED, "已确认明细不允许删除");
        bill.getLogisticsBills().remove(item);
        bill.recalcTotalAmount();
        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bill = shareBillRequestRepository.require(id);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "已提交不允许删除");
        AssertionUtils.must(bill.getLogisticsBills() == null || bill.getLogisticsBills().isEmpty(), "存在关联物流明细，不允许删除");
        shareBillRequestRepository.delete(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto submit(Long id) {
        var bill = shareBillRequestRepository.require(id);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿可提交");
        boolean allConfirmed = bill.getLogisticsBills() == null || bill.getLogisticsBills().stream()
            .allMatch(i -> i.getStatus() == ShareLogisticsBillStatus.CONFIRMED);
        AssertionUtils.must(allConfirmed, "所有账单明细全部确认后才能提交账单");
        bill.setStatus(ShareBillRequestStatus.SUBMITTED);
        if (bill.getLogisticsBills() != null) {
            bill.getLogisticsBills().forEach(item -> item.setStatus(ShareLogisticsBillStatus.CONFIRMED));
        }
        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto submitLogisticsBill(Long billId, Long itemId) {
        var bill = shareBillRequestRepository.require(billId);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿中可提交明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must(item.getDeptId() != null, "部门必填");
        AssertionUtils.must(item.getCustomer() != null, "客户必填");
        AssertionUtils.must( item.getStatus() == ShareLogisticsBillStatus.UNCONFIRMED, "只有未确认明细可提交");
        item.setStatus(ShareLogisticsBillStatus.CONFIRMED);
        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareBillRequestDto revokeLogisticsBill(Long billId, Long itemId) {
        var bill = shareBillRequestRepository.require(billId);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿中可撤回明细");
        var itemOpt = bill.findLogisticsBillById(itemId);
        AssertionUtils.must(itemOpt.isPresent(), "账单明细不存在");
        var item = itemOpt.get();
        AssertionUtils.must(item.getStatus() == ShareLogisticsBillStatus.CONFIRMED, "只有已确认明细可撤回");
        item.setStatus(ShareLogisticsBillStatus.UNCONFIRMED);
        shareBillRequestRepository.save(bill);
        return converter.toDto(bill);
    }

    @Transactional(readOnly = true)
    public Optional<ShareBillRequestDto> getById(Long id) {
        return shareBillRequestRepository.findById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareLogisticsBillIDto importLogisticsBills(Long shareBillRequestId, InputStream inputStream, String filename, long fileSize) throws Exception {
        if (fileSize <= 0) {
            return new ShareLogisticsBillIDto(false, "文件不能为空", 0, 0);
        }
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return new ShareLogisticsBillIDto(false, "只支持Excel文件(.xlsx或.xls)", 0, 0);
        }
        var bill = shareBillRequestRepository.require(shareBillRequestId);
        AssertionUtils.must(bill.getStatus() == ShareBillRequestStatus.DRAFT, "只有草稿中可导入明细");

        var params = new ImportParams();
        params.setHeadRows(1);
        List<ShareLogisticsBillImportDto> rows = ExcelImportUtil.importExcel(inputStream, ShareLogisticsBillImportDto.class, params);
        if (rows == null || rows.isEmpty()) {
            return new ShareLogisticsBillIDto(true, "导入成功，无数据", 0, 0);
        }

        int successCount = 0;
        int failCount = 0;
        for (ShareLogisticsBillImportDto row : rows) {
            if (row == null || isImportRowBlank(row)) {
                continue;
            }
            if (row.getBusinessDate() == null || row.getBusinessDate().isBlank()) {
                failCount++;
                continue;
            }
            var item = new ShareLogisticsBill();
            item.setShareBillRequest(bill);
            item.setForwarder(bill.getForwarder());
            item.setWaybillNo(row.getWaybillNo());
            item.setBusinessDate(row.getBusinessDate());
            item.setOrigin(row.getOrigin());
            item.setDestination(row.getDestination());
            item.setSender(row.getSender());
            item.setReceiver(row.getReceiver());
            item.setChargeWeight(row.getChargeWeight());
            item.setActualWeight(row.getActualWeight());
            item.setVolume(row.getVolume());
            item.setQuantity(row.getQuantity());
            item.setFeeType(row.getFeeType());
            item.setOriginalAmount(row.getOriginalAmount());
            item.setDiscountAmount(row.getDiscountAmount());
            item.setSettleAmount(row.getSettleAmount());
            item.setStatus(ShareLogisticsBillStatus.UNCONFIRMED);
            bill.getLogisticsBills().add(item);
            successCount++;
        }

        if (successCount == 0) {
            String msg = failCount > 0 ? "无有效数据：业务日期不能为空或需要转为文本格式" : "导入成功，无数据";
            return new ShareLogisticsBillIDto(failCount == 0, msg, 0, failCount);
        }
        bill.recalcTotalAmount();

        shareBillRequestRepository.save(bill);

        String msg = failCount > 0 ? "部分行未导入：业务日期不能为空或需要转为文本格式" : "导入成功";
        return new ShareLogisticsBillIDto(true, msg, successCount, failCount);
    }

    private static boolean isImportRowBlank(ShareLogisticsBillImportDto row) {
        return (row.getWaybillNo() == null || row.getWaybillNo().isBlank())
            && row.getSettleAmount() == null;
    }
}

