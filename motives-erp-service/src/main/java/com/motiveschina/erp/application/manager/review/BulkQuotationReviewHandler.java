package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BulkQuotationReviewHandler
    implements ReviewHandler<BulkQuotation> {

    public static final String BUSINESS_TYPE = "报价单";

    private final BulkQuotationRepository quotationRepository;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof BulkQuotation;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_BULK_QUOTATION);
    }

    @Override
    public DingApproval startReview(BulkQuotation quotation) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getQuotation();
        String title = buildTitle(quotation);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(quotation.getId());
        approval.getBasicInfo().setNo(quotation.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        List<FormComponentValueVo> formValues = buildFormValues(quotation);
        String processInstanceId = dingClient.startProcessInstance(
            processCode,
            dingUser.getUserId(),
            dingUser.getDeptId(),
            formValues
        );
        approval.setProcessInstanceId(processInstanceId);

        quotation.review();
        quotationRepository.save(quotation);

        return approval;
    }

    @Override
    public void handleResult(DingApproval approval) {
        Long quotationId = approval.getBasicInfo().getId();
        BulkQuotation quotation = quotationRepository.require(quotationId);

        if (quotation == null) {
            throw BusinessException.of(String.format(
                "未找到报价单, quotationId=%s, approvalId=%s",
                quotationId,
                approval.getId()
            ));
        }

        if (quotation.getStatus() != BulkQuotationStatus.REVIEW) {
            return;
        }

        if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
            if (approval.getResult() == DingApprovalResult.agree) {
                quotation.effective();
                quotationRepository.save(quotation);
            } else if (approval.getResult() == DingApprovalResult.refuse) {
                quotation.refuse();
                quotationRepository.save(quotation);
            }
        } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
            quotation.refuse();
            quotationRepository.save(quotation);
        }
    }

    @Override
    public void revokeReview(BulkQuotation quotation, DingApproval approval) {
        if (quotation.getStatus() == BulkQuotationStatus.REVIEW) {
            quotation.refuse();
            quotationRepository.save(quotation);
        } else if (quotation.getStatus() == BulkQuotationStatus.EFFECTIVE) {
            quotation.revoke();
            quotationRepository.save(quotation);
        } else {
            throw BusinessException.of("只有审批中或已生效的报价单可撤销");
        }
    }

    private List<FormComponentValueVo> buildFormValues(BulkQuotation quotation) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(
            quotation.getNo() != null ? quotation.getNo().toString() : "",
            "系统报价编号"
        ));

        formValues.add(DingClient.buildMultiSelectComponent(
            List.of(String.valueOf(ServiceUtils.getCurrentUser().getDeptId())), // 多选选项值列表
            "部门"
        ));

        formValues.add(DingClient.buildTextComponent(
            quotation.getCustomer() != null ? quotation.getCustomer().getShortName() : "",
            "客户"
        ));
        formValues.add(DingClient.buildTextComponent(quotation.getStyle().getStyleNo(), "款号"));
        formValues.add(DingClient.buildTextComponent(
            quotation.getGp() != null
                ? quotation.getGp().toString()
                : "0",
            "GP"
        ));
        if (StrUtil.isNotBlank(quotation.getAttachment())) {
            formValues.add(DingClient.buildTextComponent(quotation.getAttachment(), "附件"));
        }
        return formValues;
    }

    private String buildTitle(BulkQuotation quotation) {
        return String.format(
            "客户%s的报价单审批",
            quotation.getCustomer() != null ? quotation.getCustomer().getShortName() : ""
        );
    }

}
