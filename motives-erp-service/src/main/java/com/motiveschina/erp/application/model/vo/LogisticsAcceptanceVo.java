package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceStatus;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "订舱简要信息")
public class LogisticsAcceptanceVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱编号")
    private OrderNo no;

    @Schema(description = "买方ID")
    private Long buyerId;

    @Schema(description = "买方名称")
    private String buyerName;

    @Schema(description = "卖方ID")
    private Long sellerId;

    @Schema(description = "卖方名称")
    private String sellerName;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "报关类型")
    private CustomsType customsType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总毛重")
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重")
    private BigDecimal totalNetWeight;

    @Schema(description = "总箱数")
    private Integer totalCarton;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "总价值")
    private BigDecimal totalValue;

    @Schema(description = "集装箱数量")
    private Integer totalContainerQuantity;

    @Schema(description = "发票号列表")
    private List<String> invoiceNos;

    @Schema(description = "运输成本分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "状态")
    private LogisticsAcceptanceStatus status;

    @Schema(description = "物流受理日期")
    private LocalDate bookedAt;

    @Schema(description = "物流受理号")
    private String acceptanceNo;

    @Schema(description = "物流受理备注")
    private String acceptanceRemark;

    @Schema(description = "货物准备日期")
    private LocalDate cargoReadyAt;

    @Schema(description = "货物准备备注")
    private String cargoReadyRemark;

    @Schema(description = "发货日期")
    private LocalDate shippedAt;

    @Schema(description = "发货备注")
    private String shippedRemark;

    @Schema(description = "送达日期")
    private LocalDate deliveredAt;

    @Schema(description = "送达备注")
    private String deliveredRemark;
}
