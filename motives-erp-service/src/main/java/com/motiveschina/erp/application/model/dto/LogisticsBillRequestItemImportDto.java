package com.motiveschina.erp.application.model.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LogisticsBillRequestItemImportDto {

    /** 费用类型 */
    @Excel(name = "费用类型")
    private String feeType;

    /** 账号 */
    @Excel(name = "账号")
    private String accountNo;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 运单号 */
    @Excel(name = "运单号")
    private String waybillNo;

    /** 经手人 */
    @Excel(name = "经手人")
    private String handler;

    /** 发件日期 */
    @Excel(name = "发件日期")
    private String businessDate;

    /** 发件人 */
    @Excel(name = "发件人")
    private String sender;

    /** 发货地 */
    @Excel(name = "发货地")
    private String origin;

    /** 发件人参考信息 */
    @Excel(name = "发件人参考信息")
    private String senderReference;

    /** 发件公司 */
    @Excel(name = "发件公司")
    private String senderCompany;

    /** 收件人 */
    @Excel(name = "收件人")
    private String receiver;

    /** 目的地 */
    @Excel(name = "目的地")
    private String destination;

    /** 收件公司 */
    @Excel(name = "收件公司")
    private String receiverCompany;

    /** 计费重量 */
    @Excel(name = "计费重量")
    private String chargeWeight;

    /** 实际重量 */
    @Excel(name = "实际重量")
    private String actualWeight;

    /** 体积 */
    @Excel(name = "体积")
    private String volume;

    /** 数量 */
    @Excel(name = "数量")
    private Integer quantity;

    /** 运费 */
    @Excel(name = "运费")
    private BigDecimal freightAmount;

    /** 偏远地区费 */
    @Excel(name = "偏远地区费")
    private BigDecimal remoteFee;

    /** 超规格附加费 */
    @Excel(name = "超规格附加费")
    private BigDecimal oversizeFee;

    /** 其他费用 */
    @Excel(name = "其他费用")
    private BigDecimal otherFee;

    /** 结算金额 */
    @Excel(name = "结算金额")
    private BigDecimal settleAmount;
}
