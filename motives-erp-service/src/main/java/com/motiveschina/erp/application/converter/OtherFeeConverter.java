package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeAllocationStatus;
import com.motiveschina.erp.domain.bulk.cost.BulkCostRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 其他费用单据 DTO 转换器
 *
 * 将 OtherFee 实体转换为 OtherFeeDto，
 * 包含关联实体（付款方公司、收款方、业务人员等）的信息填充。
 */
@Component
@RequiredArgsConstructor
public class OtherFeeConverter {

    private final DingUserRepository dingUserRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkCostRepository bulkCostRepository;
    private final CustomerRepository customerRepository;

    public OtherFeeDto toDto(OtherFee entity) {
        if (entity == null) {
            return null;
        }
        var dto = new OtherFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setBillDate(entity.getBillDate());
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setBulkOrderId(entity.getBulkOrderId());
        dto.setFeeRelationType(entity.getFeeRelationType());
        dto.setOwnedCustomerId(entity.getOwnedCustomerId());
        dto.setUserId(entity.getUserId());
        dto.setDeptId(entity.getDeptId());
        dto.setPayeeType(entity.getPayeeType());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());
        dto.setDeptName(entity.getDeptName());

        dto.setIsPaid(entity.getIsPaid());
        dto.setCostStatus(entity.getCostStatus());
        dto.setCostId(entity.getCostId());

        if (entity.getPaymentRequest() != null) {
            dto.setPaymentRequestId(entity.getPaymentRequest().getId());
            dto.setPaymentRequestNo(entity.getPaymentRequest().getNo() != null ? entity.getPaymentRequest().getNo().toString() : null);
        }

        if (entity.getCostId() != null) {
            var cost = bulkCostRepository.findById(entity.getCostId()).orElse(null);
            if (cost != null && cost.getNo() != null) {
                dto.setCostNo(cost.getNo().toString());
            }
        }

        // 设置大货订单信息
        if (entity.getBulkOrderId() != null) {
            BulkOrder bulkOrder = bulkOrderRepository.findById(entity.getBulkOrderId()).orElse(null);
            if (bulkOrder != null && bulkOrder.getNo() != null) {
                dto.setBulkOrderNo(bulkOrder.getNo().toString());
            }
        }

        // 设置归属客户名称（直接查询，不做关联）
        if (entity.getOwnedCustomerId() != null) {
            Customer ownedCustomer = customerRepository.findById(entity.getOwnedCustomerId()).orElse(null);
            if (ownedCustomer != null) {
                dto.setOwnedCustomerName(ownedCustomer.getShortName() != null ? ownedCustomer.getShortName() : ownedCustomer.getName());
            }
        }

        Company payerCompany = entity.getPayerCompany();
        if (payerCompany != null) {
            dto.setPayerCompanyId(payerCompany.getId());
            dto.setPayerCompanyName(payerCompany.getName());
        }

        Supplier supplier = entity.getSupplier();
        if (supplier != null) {
            dto.setSupplierId(supplier.getId());
            dto.setSupplierName(supplier.getShortName() != null ? supplier.getShortName() : supplier.getName());
        }

        if (entity.getFactory() != null) {
            dto.setFactoryId(entity.getFactory().getId());
            dto.setFactoryName(entity.getFactory().getShortName() != null ? entity.getFactory().getShortName() : entity.getFactory().getName());
        }

        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
            dto.setCustomerName(entity.getCustomer().getShortName() != null ? entity.getCustomer().getShortName() : entity.getCustomer().getName());
        }

        if (entity.getForwarder() != null) {
            dto.setForwarderId(entity.getForwarder().getId());
            dto.setForwarderName(entity.getForwarder().getShortName() != null ? entity.getForwarder().getShortName() : entity.getForwarder().getName());
        }

        if (entity.getThirdPartyCompany() != null) {
            dto.setThirdPartyCompanyId(entity.getThirdPartyCompany().getId());
            dto.setThirdPartyCompanyName(entity.getThirdPartyCompany().getShortName() != null ? entity.getThirdPartyCompany().getShortName() : entity.getThirdPartyCompany().getName());
        }

        if (entity.getUserId() != null) {
            dingUserRepository.findById(entity.getUserId())
                .ifPresent(user -> dto.setUserName(user.getName()));
        }

dto.setSettlementPaidOffsetAmount(entity.getSettlementPaidOffsetAmount());

dto.setAllocatedAmount(entity.getAllocatedAmount() != null ? entity.getAllocatedAmount() : BigDecimal.ZERO);

dto.setAllocationStatus(entity.getAllocationStatus() != null ? entity.getAllocationStatus() : OtherFeeAllocationStatus.UNALLOCATED);

return dto;
    }
}

