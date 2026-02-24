package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.develop.order.SampleOrderResult;
import com.motiveschina.erp.domain.develop.order.SampleOrderStatus;
import com.motiveschina.erp.domain.develop.order.SampleOrderType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "打样单简单信息")
public class SampleOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "打样单号")
    private OrderNo no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "总件数")
    private Integer totalQuantity;

    @Schema(description = "已生产数")
    private Integer producedQuantity;

    @Schema(description = "已收货数")
    private Integer receivedQuantity;

    @Schema(description = "已发货数")
    private Integer deliveredQuantity;

    @Schema(description = "收费总额")
    private BigDecimal totalChargeAmount;

    @Schema(description = "收费币种")
    private String chargeCurrency;

    @Schema(description = "状态")
    private SampleOrderStatus status;

    @Schema(description = "类型")
    private SampleOrderType type;

    @Schema(description = "结果")
    private SampleOrderResult result;

    @Schema(description = "客户要求")
    private String requirement;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "轮次号")
    private String roundNo;
}
