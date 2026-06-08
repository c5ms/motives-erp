package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CostManager;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.bulk.cost.BulkCostRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BulkCostReviewHandler implements ReviewHandler<BulkCost> {

    private final BulkCostRepository bulkCostRepository;
    private final DingProperties dingProperties;
    private final CostManager costManager;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof BulkCost;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_SHIPMENT_COST);
    }

    @Override
    public BulkCost retrieveDomain(DingApproval approval) {
        Long costId = approval.getBasicInfo().getId();
        return bulkCostRepository.require(costId);
    }

    @Override
    public DingApproval toDingApproval(BulkCost cost) {
        User user = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getCost();
        String title = buildTitle(cost);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(user.getDingUserId());
        approval.setOriginatorDeptId(user.getDingDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(user.getDingUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(cost.getId());
        approval.getBasicInfo().setNo(cost.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(BulkCost cost) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(cost.getNo() != null ? cost.getNo().toString() : "", "系统走货成本单编号"));
        formValues.add(DingClient.buildMultiSelectComponent(List.of(String.valueOf(ServiceUtils.getCurrentUser().getDingDeptId())), "部门"));
        formValues.add(DingClient.buildTextComponent(cost.getCustomer() != null ? cost.getCustomer().getShortName() : "", "客户"));
        return formValues;
    }

    @Override
    public void start(BulkCost cost) {
        cost.review();
        bulkCostRepository.save(cost);
    }

    @Override
    public void terminate(BulkCost cost) {
        cost.refuse();
        bulkCostRepository.save(cost);
    }

    @Override
    public void refuse(BulkCost cost) {
        cost.refuse();
        bulkCostRepository.save(cost);
    }

    @Override
    public void agree(BulkCost cost) {
        cost.effective();
        bulkCostRepository.save(cost);
        costManager.submitBulkCost(cost);
    }

    private String buildTitle(BulkCost cost) {
        return String.format("客户%s的走货成本单审批", cost.getCustomer() != null ? cost.getCustomer().getShortName() : "");
    }
}
