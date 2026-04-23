package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.domain.financial.OtherFee;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
    private final DingDeptRepository dingDeptRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentCostRepository bulkShipmentCostRepository;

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
        dto.setUserId(entity.getUserId());
        dto.setDeptId(entity.getDeptId());
        dto.setPayeeType(entity.getPayeeType());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());

        dto.setIsPaid(entity.getIsPaid());
        dto.setCostStatus(entity.getCostStatus());
        dto.setCostId(entity.getCostId());

        if (entity.getPaymentRequest() != null) {
            dto.setPaymentRequestId(entity.getPaymentRequest().getId());
            dto.setPaymentRequestNo(entity.getPaymentRequest().getNo() != null ? entity.getPaymentRequest().getNo().toString() : null);
        }

        if (entity.getCostId() != null) {
            var cost = bulkShipmentCostRepository.findById(entity.getCostId()).orElse(null);
            if (cost != null && cost.getNo() != null) {
                dto.setCostNo(cost.getNo().toString());
            }
        }

        if (entity.getBulkOrderId() != null) {
            BulkOrder bulkOrder = bulkOrderRepository.findById(entity.getBulkOrderId()).orElse(null);
            if (bulkOrder != null && bulkOrder.getNo() != null) {
                dto.setBulkOrderNo(bulkOrder.getNo().toString());
            }
            if (bulkOrder != null && bulkOrder.getCustomer() != null) {
                var customer = bulkOrder.getCustomer();
                dto.setBulkOrderCustomerName(customer.getShortName() != null ? customer.getShortName() : customer.getName());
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
        if (entity.getDeptId() != null) {
            dingDeptRepository.findByDeptId(entity.getDeptId())
                .ifPresent(dept -> dto.setDeptName(dept.getName()));
        }

        return dto;
    }
}

