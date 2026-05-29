package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.PurchaseSampleApplicationAction;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationSimpleDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleDetailDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplication;
import com.motiveschina.erp.domain.purchase.PurchaseSampleDetail;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestRepository;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PurchaseSampleApplicationConverter {

    private final ActionManager actionManager;
    private final DingUserRepository dingUserRepository;
    private final PaymentRequestRepository paymentRequestRepository;

    public PurchaseSampleApplicationDto toDto(PurchaseSampleApplication entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, PurchaseSampleApplicationDto.class,
            PurchaseSampleApplication.Fields.customer,
            PurchaseSampleApplication.Fields.supplier);

        dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
        dto.setCustomer(entity.getCustomer() != null
            ? BeanUtil.copyProperties(entity.getCustomer(), CustomerVo.class)
            : null);

        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(entity.getSupplier() != null
            ? BeanUtil.copyProperties(entity.getSupplier(), SupplierVo.class)
            : null);

        if (entity.getCreateBy() != null) {
            dingUserRepository.findById(entity.getCreateBy())
                .ifPresent(user -> dto.setCreator(user.getName()));
        }

        if (entity.getDetails() != null && !entity.getDetails().isEmpty()) {
            dto.setDetails(entity.getDetails().stream()
                .map(this::toDetailDto)
                .collect(Collectors.toList()));
        } else {
            dto.setDetails(Collections.emptyList());
        }

        if (entity.getPaymentRequestId() != null) {
            dto.setPaymentRequestId(entity.getPaymentRequestId());
            paymentRequestRepository.findById(entity.getPaymentRequestId())
                .ifPresent(pr -> dto.setPaymentRequestNo(pr.getNo() != null ? pr.getNo().toString() : null));
        }

        dto.setAction(actionManager.getPermission(entity, PurchaseSampleApplicationAction.class));

        return dto;
    }

    public PurchaseSampleDetailDto toDetailDto(PurchaseSampleDetail entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, PurchaseSampleDetailDto.class,
            PurchaseSampleDetail.Fields.supplier);

        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(entity.getSupplier() != null
            ? BeanUtil.copyProperties(entity.getSupplier(), SupplierVo.class)
            : null);

        return dto;
    }

    public PurchaseSampleApplicationSimpleDto toSimpleDto(PurchaseSampleApplication entity) {
        if (entity == null) return null;

        var dto = new PurchaseSampleApplicationSimpleDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setSampleCategory(entity.getSampleCategory());
        dto.setApplicationCategory(entity.getApplicationCategory());
        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplierName(entity.getSupplier() != null
            ? (entity.getSupplier().getShortName() != null ? entity.getSupplier().getShortName() : entity.getSupplier().getName())
            : null);
        dto.setCurrency(entity.getCurrency());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setPurchaseManager(entity.getPurchaseManager());

        if (entity.getDetails() != null && !entity.getDetails().isEmpty()) {
            dto.setDetails(entity.getDetails().stream()
                .map(this::toDetailDto)
                .collect(Collectors.toList()));
        } else {
            dto.setDetails(Collections.emptyList());
        }

        return dto;
    }
}