package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.MaterialPriceManager;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceRepository;
import com.motiveschina.erp.domain.material.price.MaterialPriceType;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPriceReviewHandler implements ReviewHandler<MaterialPrice> {

    private final MaterialPriceRepository materialPriceRepository;
    private final MaterialPriceManager materialPriceManager;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof MaterialPrice;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_MATERIAL_PRICE);
    }

    @Override
    public MaterialPrice retrieveDomain(DingApproval approval) {
        Long priceId = approval.getBasicInfo().getId();
        return materialPriceRepository.require(priceId);
    }

    @Override
    public DingApproval toDingApproval(MaterialPrice materialPrice) {
        User user = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getMaterialPrice();
        String title = buildTitle(materialPrice);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(user.getDingUserId());
        approval.setOriginatorDeptId(user.getDingDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(user.getDingUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(materialPrice.getId());
        approval.getBasicInfo().setNo(materialPrice.getNo());

        return approval;
    }

    @Override
    public List<FormComponentValueVo> toDingForm(MaterialPrice materialPrice) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(materialPrice), "标题"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getId() != null ? materialPrice.getId().toString() : "", "价格ID"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getMaterial() != null ? materialPrice.getMaterial().getInvoiceName() : "", "物料名称"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getMaterial() != null ? materialPrice.getMaterial().getSupplierArticle() : "", "供应商品号"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getPriceType() != null ? materialPrice.getPriceType().getLabel() : "", "价格类型"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getCustomer() != null ? materialPrice.getCustomer().getShortName() : "", "客户"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getPrice() != null ? materialPrice.getPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "含税单价"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getCurrency() != null ? materialPrice.getCurrency() : "", "币种"));
        formValues.add(DingClient.buildTextComponent(materialPrice.getRemark() != null ? materialPrice.getRemark() : "", "备注"));
        return formValues;
    }

    @Override
    public void start(MaterialPrice materialPrice) {
        materialPrice.submitReview();
        materialPriceRepository.save(materialPrice);
    }

    @Override
    public void terminate(MaterialPrice materialPrice) {
        materialPrice.reject();
        materialPriceRepository.save(materialPrice);
    }

    @Override
    public void refuse(MaterialPrice materialPrice) {
        materialPrice.reject();
        materialPriceRepository.save(materialPrice);
    }

    @Override
    public void agree(MaterialPrice materialPrice) {
        materialPriceManager.agree(materialPrice);
    }

    private String buildTitle(MaterialPrice materialPrice) {
        var materialName = materialPrice.getMaterial() != null ? materialPrice.getMaterial().getInvoiceName() : "";
        var priceTypeLabel = materialPrice.getPriceType() != null ? materialPrice.getPriceType().getLabel() : "";
        var customerName = materialPrice.getPriceType() == MaterialPriceType.EXCLUSIVE && materialPrice.getCustomer() != null
            ? "(" + materialPrice.getCustomer().getShortName() + ")"
            : "";
        return String.format("物料价格审批 - %s %s%s", materialName, priceTypeLabel, customerName);
    }
}