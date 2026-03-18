package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "订舱简要信息")
public class DeliveryBookingVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱编号")
    private OrderNo no;

    @Schema(description = "买方ID")
    private Long buyerId;

    @Schema(description = "买方")
    private CompanyVo buyer;

    @Schema(description = "卖方ID")
    private Long sellerId;

    @Schema(description = "卖方")
    private CompanyVo seller;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;

    @Schema(description = "报关模式")
    private DeliveryTradeMode tradeMode;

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

    @Schema(description = "费用分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "状态")
    private DeliveryBookingStatus status;

    @Schema(description = "订舱日期")
    private LocalDate bookedAt;

    @Schema(description = "订舱号")
    private String bookingNo;

    @Schema(description = "订舱备注")
    private String bookingRemark;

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
