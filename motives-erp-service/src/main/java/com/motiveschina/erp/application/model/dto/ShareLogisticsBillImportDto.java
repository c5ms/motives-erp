package com.motiveschina.erp.application.model.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ShareLogisticsBillImportDto {

    @Excel(name = "运单号")
    private String waybillNo;

    @Excel(name = "业务日期")
    private String businessDate;

    @Excel(name = "发货地")
    private String origin;

    @Excel(name = "目的地")
    private String destination;

    @Excel(name = "寄件人")
    private String sender;

    @Excel(name = "收件人")
    private String receiver;

    @Excel(name = "计费重量")
    private String chargeWeight;

    @Excel(name = "实际重量")
    private String actualWeight;

    @Excel(name = "体积")
    private String volume;

    @Excel(name = "数量")
    private Integer quantity;

    @Excel(name = "费用类型")
    private String feeType;

    @Excel(name = "原始金额")
    private BigDecimal originalAmount;

    @Excel(name = "折扣金额")
    private BigDecimal discountAmount;

    @Excel(name = "结算金额")
    private BigDecimal settleAmount;
}

