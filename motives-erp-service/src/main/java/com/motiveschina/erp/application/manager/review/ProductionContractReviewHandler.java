package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.production.schedule.*;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;


/**
 * 加工合同审批处理器
 * <p>
 * 职责：
 * - 发起加工合同审批流程
 * - 处理审批结果回调
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionContractReviewHandler implements ReviewHandler<ProductionContract> {

    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionManager productionManager;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof ProductionContract;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_PRODUCTION_CONTRACT);
    }

    @Override
    public ProductionContract retrieveDomain(DingApproval approval) {
        Long contractId = approval.getBasicInfo().getId();
        return productionContractRepository.require(contractId);
    }

    @Override
    public List<FormComponentValueVo> toDingForm(ProductionContract t) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(t), "标题"));
        formValues.add(DingClient.buildTextComponent(
            t.getNo() != null ? t.getNo().toString() : "",
            "合同编号"
        ));
        formValues.add(DingClient.buildTextComponent(
            t.getAmount().getTotalAmountWithTax() != null
                ? t.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString()
                : "0.00",
            "完税金额"
        ));
        formValues.add(DingClient.buildTextComponent(
            t.getCustomer() != null ? t.getCustomer().getShortName() : "",
            "客户"
        ));
        formValues.add(DingClient.buildTextComponent(
            t.getProductionFactory() != null ? t.getProductionFactory().getShortName() : "",
            "供应商"
        ));
        formValues.add(DingClient.buildTextComponent(
            buildProductionDetailText(t),
            "采购明细"
        ));
        return formValues;

    }


    @Override
    public DingApproval toDingApproval(ProductionContract contract) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getProduction();
        String title = buildTitle(contract);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(contract.getId());
        approval.getBasicInfo().setNo(contract.getNo());

        return approval;
    }


    @Override
    public void start(ProductionContract contract) {
        contract.reviewing();
        productionContractRepository.save(contract);
    }

    @Override
    public void terminate(ProductionContract productionContract) {
        productionContract.refused();
        productionContractRepository.save(productionContract);
    }

    @Override
    public void refuse(ProductionContract productionContract) {
        productionContract.refused();
        productionContractRepository.save(productionContract);
    }

    @Override
    public void agree(ProductionContract productionContract) {
        productionManager.submit(productionContract);
    }


    private String buildTitle(ProductionContract contract) {
        return String.format(
            "客户%s&%s的加工合同",
            contract.getCustomer() != null ? contract.getCustomer().getShortName() : "",
            contract.getProductionFactory() != null ? contract.getProductionFactory().getShortName() : ""
        );
    }

    private String buildProductionDetailText(ProductionContract contract) {
        List<ProductionSchedule> schedules = productionScheduleRepository.findByContract_Id(contract.getId());
        if (CollectionUtils.isEmpty(schedules)) {
            return "";
        }

        List<String> lines = new ArrayList<>();
        lines.add("款号\t\t数量\t\t单价\t\t金额\t\t附加费");

        for (ProductionSchedule schedule : schedules) {
            String styleCode = schedule.getStyle() != null ? schedule.getStyle().getStyleNo() : "";
            String quantity = schedule.getScheduleQty() != null ? String.valueOf(schedule.getScheduleQty()) : "0";
            String unitPrice = schedule.getUnitPrice() != null
                ? schedule.getUnitPrice().setScale(2, RoundingMode.HALF_UP).toString()
                : "0.00";
            String amount = schedule.getProductionAmount() != null
                ? schedule.getProductionAmount().setScale(2, RoundingMode.HALF_UP).toString()
                : "0.00";
            String extraFee = schedule.getExtraAmount() != null
                ? schedule.getExtraAmount().setScale(2, RoundingMode.HALF_UP).toString()
                : "0.00";
            lines.add(String.format("%s\t%s\t%s\t%s\t%s", styleCode, quantity, unitPrice, amount, extraFee));
        }

        return String.join("\n", lines);
    }
}
