package com.motiveschina.erp.application.service.manager;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalFormComponentManager {

    private final DingClient dingClient;
    private final DingProperties dingProperties;
    public void startPurchaseProcessInstance(PurchaseContract contract) {
        DingUser user = (DingUser) ServiceUtils.getCurrentUser();
        var formComponentValues = new ArrayList<OapiProcessinstanceCreateRequest.FormComponentValueVo>();
        var processCode = dingProperties.getProcess().getPurchase();
        String title ="客户"+ contract.getCustomer().getShortName() +
            "&" +
            contract.getSupplier().getShortName() +
            "的采购合同";
        formComponentValues.add(DingClient.buildTextComponent(title, "标题"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getAmount() != null && contract.getAmount().getTotalAmountWithTax() != null
            ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));
        var detailText = buildPurchaseDetailText(contract);
        formComponentValues.add(DingClient.buildTextComponent(detailText, "采购明细"));
        dingClient.startProcessInstance(processCode, user.getUserId(), user.getDeptId(),  formComponentValues);
    }
    private String buildPurchaseDetailText(PurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }
        var lines = new ArrayList<String>();
        lines.add("物料\t\t颜色\t\t尺码\t\t数量\t\t单价\t\t金额");
        for (var entry : contract.getEntries()) {
            var materialName = entry.getMaterial() != null ? entry.getMaterial().getName() : "";
            var materialColor = entry.getMaterialColor() != null ? entry.getMaterialColor() : "";
            var materialSize = entry.getMaterialSize() != null ? entry.getMaterialSize() : "";
            var quantity = entry.getQuantity() != null ? entry.getQuantity().setScale(2, RoundingMode.HALF_UP).toString().toString() : "0";
            var unitPrice = entry.getUnitPrice() != null ? entry.getUnitPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var amount = entry.getAmount() != null && entry.getAmount().getTotalAmountWithTax() != null
                ? entry.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var line = String.format("%s\t%s\t%s\t%s\t%s\t%s",
                materialName, materialColor, materialSize, quantity, unitPrice, amount);
            lines.add(line);
        }
        return String.join("\n", lines);
    }
}
