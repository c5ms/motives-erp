package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.shared.model.TransportType;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "走货计划")
public class BulkShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "编号")
    private No no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "实际走货船期")
    private LocalDate shipDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "运输类型")
    private TransportType transportType;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "生产排产ID")
    private Long productionScheduleId;

    @Schema(description = "出运委托ID")
    private Long deliveryRequestId;

    @Schema(description = "出运委托", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryRequestVo deliveryRequest;

    @Schema(description = "货运单ID")
    private Long deliveryOrderId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "走货数量")
    private Integer quantity;

    @Schema(description = "单件毛重")
    private BigDecimal grossWeight;

    @Schema(description = "单件净重")
    private BigDecimal netWeight;

    @Schema(description = "总毛重（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalNetWeight;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "挂法")
    private String hangingMethod;

    @Schema(description = "纸箱箱型")
    private String cartonType;

    @Schema(description = "纸箱数量")
    private Integer cartonQuantity;

    @Schema(description = "总价（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "包装方式")
    private String packing;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentStatus status;

    @Schema(description = "走货完成（该产线最后一次走货）")
    private Boolean isFinal;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
