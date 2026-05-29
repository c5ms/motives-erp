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
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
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
public class BulkBudgetReviewHandler implements ReviewHandler<BulkBudget> {

    private final BulkBudgetRepository budgetRepository;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof BulkBudget;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_BULK_BUDGET);
    }

    @Override
    public BulkBudget retrieveDomain(DingApproval approval) {
        Long budgetId = approval.getBasicInfo().getId();
        return budgetRepository.require(budgetId);
    }

    @Override
    public DingApproval toDingApproval(BulkBudget budget) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getBudget();
        String title = buildTitle(budget);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(budget.getId());
        approval.getBasicInfo().setNo(budget.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(BulkBudget budget) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(budget.getNo() != null ? budget.getNo().toString() : "", "系统预算编号"));
        formValues.add(DingClient.buildMultiSelectComponent(List.of(String.valueOf(ServiceUtils.getCurrentUser().getDingDeptId())), "部门"));
        formValues.add(DingClient.buildTextComponent(budget.getCustomer() != null ? budget.getCustomer().getShortName() : "", "客户"));
        return formValues;
    }

    @Override
    public void start(BulkBudget budget) {
        budget.review();
        budgetRepository.save(budget);
    }

    @Override
    public void terminate(BulkBudget budget) {
        budget.refuse();
        budgetRepository.save(budget);
    }

    @Override
    public void refuse(BulkBudget budget) {
        budget.refuse();
        budgetRepository.save(budget);
    }

    @Override
    public void agree(BulkBudget budget) {
        budget.effective();
        budgetRepository.save(budget);
    }

    private String buildTitle(BulkBudget budget) {
        return String.format("客户%s的大货预算审批", budget.getCustomer() != null ? budget.getCustomer().getShortName() : "");
    }
}
