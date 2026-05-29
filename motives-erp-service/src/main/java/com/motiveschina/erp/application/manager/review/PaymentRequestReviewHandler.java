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
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestRepository;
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
public class PaymentRequestReviewHandler implements ReviewHandler<PaymentRequest> {

    private final PaymentRequestRepository paymentRequestRepository;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof PaymentRequest;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_PAYMENT_REQUEST);
    }

    @Override
    public PaymentRequest retrieveDomain(DingApproval approval) {
        Long requestId = approval.getBasicInfo().getId();
        return paymentRequestRepository.require(requestId);
    }

    @Override
    public DingApproval toDingApproval(PaymentRequest request) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getPayment();
        String title = buildTitle(request);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(request.getId());
        approval.getBasicInfo().setNo(request.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(PaymentRequest request) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(request.getNo() != null ? request.getNo().toString() : "", "系统付款编号"));
        formValues.add(DingClient.buildMultiSelectComponent(List.of(String.valueOf(ServiceUtils.getCurrentUser().getDingDeptId())), "部门"));
        return formValues;
    }

    @Override
    public void start(PaymentRequest request) {
        request.review();
        paymentRequestRepository.save(request);
    }

    @Override
    public void terminate(PaymentRequest request) {
        request.refuse();
        paymentRequestRepository.save(request);
    }

    @Override
    public void refuse(PaymentRequest request) {
        request.refuse();
        paymentRequestRepository.save(request);
    }

    @Override
    public void agree(PaymentRequest request) {
        request.effective();
        paymentRequestRepository.save(request);
    }

    private String buildTitle(PaymentRequest request) {
        return String.format("%s的付款申请审批", getPayeeName(request));
    }

    private String getPayeeName(PaymentRequest request) {
        String name = "";
        if (request.getPayeeType() != null) {
            switch (request.getPayeeType()) {
                case SUPPLIER -> name = request.getSupplier() != null ? request.getSupplier().getShortName() : "";
                case FACTORY -> name = request.getFactory() != null ? request.getFactory().getShortName() : "";
                case FORWARDER -> name = request.getForwarder() != null ? request.getForwarder().getShortName() : "";
                case CUSTOMER -> name = request.getCustomer() != null ? request.getCustomer().getShortName() : "";
                case THIRD_COMPANY -> name = request.getThirdCompany() != null ? request.getThirdCompany().getShortName() : "";
            }
        }
        return name;
    }
}
