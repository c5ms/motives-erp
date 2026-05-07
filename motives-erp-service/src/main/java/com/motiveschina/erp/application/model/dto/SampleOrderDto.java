package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.develop.order.SampleOrderResult;
import com.motiveschina.erp.domain.develop.order.SampleOrderStatus;
import com.motiveschina.erp.domain.develop.order.SampleOrderType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "打样单")
public class SampleOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "打样单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "打样轮次")
    private String roundNo;

    @Schema(description = "客户要求")
    private String requirement;

    @Schema(description = "收费币种")
    private String chargeCurrency;

    @Schema(description = "状态")
    private SampleOrderStatus status = SampleOrderStatus.DRAFT;

    @Schema(description = "结果")
    private SampleOrderResult result = SampleOrderResult.PENDING;

    @Schema(description = "类型")
    private SampleOrderType type = SampleOrderType.INITIAL;

    @Schema(description = "收费总额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalChargeAmount = BigDecimal.ZERO;

    @Schema(description = "总件数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalQuantity;

    @Schema(description = "已收件数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer receivedQuantity = 0;

    @Schema(description = "已发货件数", accessMode = Schema.AccessMode.READ_ONLY)
    @Column(name = "delivered_quantity")
    private Integer deliveredQuantity = 0;

    @Valid
    @Schema(description = "打样条目")
    private List<SampleOrderItemDto> items;

    @Valid
    @Schema(description = "收费明细")
    private List<SampleOrderChargeDto> charges;

    @Valid
    @Schema(description = "样品BOM明细")
    private List<SampleBomDto> boms;

    @Schema(description = "所有BOM物料是否齐备", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isAllBomReady;


    @Data
    @Schema(description = "打样条目")
    public static class SampleOrderItemDto {
        @Schema(description = "ID")
        private Long id;
        @Schema(description = "颜色")
        private String color;
        @Schema(description = "尺码")
        private String size;
        @Schema(description = "数量")
        private Integer quantity;
        @Schema(description = "描述")
        private String description;
    }

    @Data
    @Schema(description = "打样收费")
    public static class SampleOrderChargeDto {
        @Schema(description = "ID")
        private Long id;
        @Schema(description = "费用类型")
        private String feeType;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "备注")
        private String remark;
    }

}
