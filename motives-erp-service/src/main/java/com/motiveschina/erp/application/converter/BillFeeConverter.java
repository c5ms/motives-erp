package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BillFeeDto;
import com.motiveschina.erp.domain.financial.BillFee;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BillFeeConverter {

    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final BulkOrderRepository bulkOrderRepository;

    public BillFeeDto toDto(BillFee entity) {
        if (entity == null) {
            return null;
        }
        var dto = new BillFeeDto();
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
        dto.setPayerType(entity.getPayerType());
        dto.setPayeeType(entity.getPayeeType());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());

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

        Company company = entity.getCompany();
        if (company != null) {
            dto.setCompanyId(company.getId());
            dto.setCompanyName(company.getName());
        }

        Supplier supplier = entity.getSupplier();
        if (supplier != null) {
            dto.setSupplierId(supplier.getId());
            dto.setSupplierName(supplier.getShortName() != null ? supplier.getShortName() : supplier.getName());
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

