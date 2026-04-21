package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "订舱")
public class DeliveryBookingDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "订舱编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "买方ID")
    private Long buyerId;

    @Schema(description = "买方信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo buyer;

    @Schema(description = "卖方ID")
    private Long sellerId;

    @Schema(description = "卖方信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo seller;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;

    @Schema(description = "报关模式")
    private DeliveryTradeMode tradeMode;

    @Schema(description = "费用分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总毛重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalNetWeight;

    @Schema(description = "总箱数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalCarton;

    @Schema(description = "总集装箱数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalContainerQuantity;

    @Schema(description = "总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalVolume;

    @Schema(description = "总价值", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalValue;

    @Schema(description = "加价后总价值", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal adjustedTotalValue;

    @Schema(description = "发票号汇总", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> invoiceNos;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryBookingStatus status;

    @Schema(description = "订舱日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate bookedAt;
    @Schema(description = "订舱编号(货代)", accessMode = Schema.AccessMode.READ_ONLY)
    private String bookingNo;
    @Schema(description = "订舱备注", accessMode = Schema.AccessMode.READ_ONLY)
    private String bookingRemark;

    @Schema(description = "齐货日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate cargoReadyAt;
    @Schema(description = "齐货备注", accessMode = Schema.AccessMode.READ_ONLY)
    private String cargoReadyRemark;

    @Schema(description = "出运日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate shippedAt;
    @Schema(description = "出运备注", accessMode = Schema.AccessMode.READ_ONLY)
    private String shippedRemark;

    @Schema(description = "送达日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate deliveredAt;
    @Schema(description = "送达备注", accessMode = Schema.AccessMode.READ_ONLY)
    private String deliveredRemark;

    @Valid
    @Schema(description = "费用预计")
    private List<DeliveryBookingFeeDto> fees;


}
