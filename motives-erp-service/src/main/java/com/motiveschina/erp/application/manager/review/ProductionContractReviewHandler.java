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
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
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
public class ProductionContractReviewHandler
    implements ReviewHandler<ProductionContract> {

    public static final String BUSINESS_TYPE = "加工合同";

    private final ProductionContractRepository productionContractRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionManager productionManager;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof ProductionContract;
    }

    @Override
    public boolean supports(DingApproval approval) {
       return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_PRODUCTION_CONTRACT);
    }

    @Override
    public DingApproval startReview(ProductionContract contract) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getProduction();
        String title = buildTitle(contract);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(contract.getId());
        approval.getBasicInfo().setNo(contract.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        List<FormComponentValueVo> formValues = buildFormValues(contract);
        String processInstanceId = dingClient.startProcessInstance(
            processCode,
            dingUser.getUserId(),
            dingUser.getDeptId(),
            formValues
        );
        approval.setProcessInstanceId(processInstanceId);

        contract.setStatus(ProductionContractStatus.REVIEW);
        productionContractRepository.save(contract);

        return approval;
    }

    @Override
    public void handleResult(DingApproval approval) {
        Long contractId = approval.getBasicInfo().getId();
        ProductionContract contract = productionContractRepository.require(contractId);

        if (contract == null) {
            throw BusinessException.of(String.format(
                "未找到加工合同, contractId=%s, approvalId=%s",
                contractId,
                approval.getId()
            ));
        }

        if (contract.getStatus() != ProductionContractStatus.REVIEW) {
            return;
        }

        if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
            if (approval.getResult() == DingApprovalResult.agree) {
                productionManager.effectiveContract(contract);
            } else if (approval.getResult() == DingApprovalResult.refuse) {
                contract.setStatus(ProductionContractStatus.REFUSE);
                productionContractRepository.save(contract);
            }
        } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
            contract.setStatus(ProductionContractStatus.REFUSE);
            productionContractRepository.save(contract);
        }
    }

    @Override
    public void revokeReview(ProductionContract contract, DingApproval approval) {
        if (contract.getStatus() == ProductionContractStatus.REVIEW) {
            contract.setStatus(ProductionContractStatus.REFUSE);
            productionContractRepository.save(contract);
        } else if (contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
            productionManager.revokeContract(contract);
        } else {
            throw BusinessException.of("只有审批中或已生效的合同可撤销");
        }
    }

    private List<FormComponentValueVo> buildFormValues(ProductionContract contract) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(contract), "标题"));
        formValues.add(DingClient.buildTextComponent(
            contract.getNo() != null ? contract.getNo().toString() : "",
            "合同编号"
        ));
        formValues.add(DingClient.buildTextComponent(
            contract.getAmount().getTotalAmountWithTax() != null
                ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString()
                : "0.00",
            "完税金额"
        ));
        formValues.add(DingClient.buildTextComponent(
            contract.getCustomer() != null ? contract.getCustomer().getShortName() : "",
            "客户"
        ));
        formValues.add(DingClient.buildTextComponent(
            contract.getProductionFactory() != null ? contract.getProductionFactory().getShortName() : "",
            "供应商"
        ));
        formValues.add(DingClient.buildTextComponent(
            buildProductionDetailText(contract),
            "采购明细"
        ));
        return formValues;
    }

    private String buildTitle(ProductionContract contract) {
        return String.format(
            "客户%s&%s的加工合同",
            contract.getCustomer() != null ? contract.getCustomer().getShortName() : "",
            contract.getProductionFactory() != null ? contract.getProductionFactory().getShortName() : ""
        );
    }

    private String buildProductionDetailText(ProductionContract contract) {
        List<ProductionSchedule> schedules = productionScheduleRepository.findByContractId(contract.getId());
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
