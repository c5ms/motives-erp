package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 成衣走货计划DTO（出口险详情页展示）
 */
@Data
@Schema(description = "成衣走货计划信息（出口险详情页）")
public class SinosureBulkShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "成衣走货计划号")
    private String no;

    @Schema(description = "客户信息")
    private CustomerVo customerVo;

    @Schema(description = "中信保买方代码")
    private String insuranceBuyerCode;

    @Schema(description = "合同付款方式")
    private String paymentMethod;

    @Schema(description = "账期天数")
    private Integer creditDays;

    @Schema(description = "离港时间")
    private LocalDate departureDate;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "货币代码")
    private String currency;

    @Schema(description = "投保金额")
    private BigDecimal insuredAmount;

    @Schema(description = "海关商品代码")
    private String hsCode;

    @Schema(description = "操作权限")
    private ActionVo action;

    @Data
    @Schema(description = "客户信息")
    public static class CustomerVo {
        @Schema(description = "客户ID")
        private Long id;

        @Schema(description = "客户简称")
        private String shortName;
    }

    @Data
    @Schema(description = "操作权限")
    public static class ActionVo {
        @Schema(description = "是否可移除")
        private Boolean unlink;
    }
}