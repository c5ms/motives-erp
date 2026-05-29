package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialReceiptReviewHandler implements ReviewHandler<MaterialReceipt> {

    private final MaterialReceiptRepository receiptRepository;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof MaterialReceipt;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT);
    }

    @Override
    public MaterialReceipt retrieveDomain(DingApproval approval) {
        Long receiptId = approval.getBasicInfo().getId();
        return receiptRepository.require(receiptId);
    }

    @Override
    public DingApproval toDingApproval(MaterialReceipt receipt) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getReceipt();
        String title = buildTitle(receipt);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(receipt.getId());
        approval.getBasicInfo().setNo(receipt.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(MaterialReceipt receipt) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(receipt.getNo() != null ? receipt.getNo().toString() : "", "系统收料编号"));
        formValues.add(DingClient.buildMultiSelectComponent(List.of(String.valueOf(ServiceUtils.getCurrentUser().getDingDeptId())), "部门"));
        formValues.add(DingClient.buildTextComponent(receipt.getCustomer() != null ? receipt.getCustomer().getShortName() : "", "客户"));
        return formValues;
    }

    @Override
    public void start(MaterialReceipt receipt) {
        receipt.review();
        receiptRepository.save(receipt);
    }

    @Override
    public void terminate(MaterialReceipt receipt) {
        receipt.refuse();
        receiptRepository.save(receipt);
    }

    @Override
    public void refuse(MaterialReceipt receipt) {
        receipt.refuse();
        receiptRepository.save(receipt);
    }

    @Override
    public void agree(MaterialReceipt receipt) {
        receipt.effective();
        receiptRepository.save(receipt);
    }

    private String buildTitle(MaterialReceipt receipt) {
        return String.format("供应商%s的采购收料审批", receipt.getSupplier() != null ? receipt.getSupplier().getShortName() : "");
    }
}
