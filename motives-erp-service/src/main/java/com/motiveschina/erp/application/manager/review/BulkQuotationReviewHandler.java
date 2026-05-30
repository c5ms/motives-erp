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
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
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
public class BulkQuotationReviewHandler implements ReviewHandler<BulkQuotation> {

    private final BulkQuotationRepository quotationRepository;
    private final SystemGroupRepository systemGroupRepository;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof BulkQuotation;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_BULK_QUOTATION);
    }

    @Override
    public BulkQuotation retrieveDomain(DingApproval approval) {
        Long quotationId = approval.getBasicInfo().getId();
        return quotationRepository.require(quotationId);
    }

    @Override
    public DingApproval toDingApproval(BulkQuotation quotation) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getQuotation();
        String title = buildTitle(quotation);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(quotation.getId());
        approval.getBasicInfo().setNo(quotation.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(BulkQuotation quotation) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(quotation.getNo() != null ? quotation.getNo().toString() : "", "系统报价编号"));
        Long currentDeptId = systemGroupRepository.findByCode(ServiceUtils.getCurrentUser().getDeptCode())
            .map(SystemGroup::getDeptId)
            .orElse(null);
        formValues.add(DingClient.buildMultiSelectComponent(List.of(String.valueOf(currentDeptId)), "审批部门"));
        formValues.add(DingClient.buildTextComponent(quotation.getCustomer() != null ? quotation.getCustomer().getShortName() : "", "客户"));
        formValues.add(DingClient.buildTextComponent(quotation.getStyle().getStyleNo(), "款号"));
        formValues.add(DingClient.buildTextComponent(quotation.getGp() != null ? quotation.getGp().toString() : "0", "GP"));
        if (StrUtil.isNotBlank(quotation.getAttachment())) {
            formValues.add(DingClient.buildTextComponent(quotation.getAttachment(), "附件"));
        }
        return formValues;
    }

    @Override
    public void start(BulkQuotation quotation) {
        quotation.review();
        quotationRepository.save(quotation);
    }

    @Override
    public void terminate(BulkQuotation quotation) {
        quotation.refuse();
        quotationRepository.save(quotation);
    }

    @Override
    public void refuse(BulkQuotation quotation) {
        quotation.refuse();
        quotationRepository.save(quotation);
    }

    @Override
    public void agree(BulkQuotation quotation) {
        quotation.effective();
        quotationRepository.save(quotation);
    }

    private String buildTitle(BulkQuotation quotation) {
        return String.format("客户%s的报价单审批", quotation.getCustomer() != null ? quotation.getCustomer().getShortName() : "");
    }
}
