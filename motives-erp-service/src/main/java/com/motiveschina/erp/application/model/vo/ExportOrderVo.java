package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.ContainerMode;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.shipment.order.ExportOrderStatus;
import com.motiveschina.erp.domain.core.model.TransportType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "出口单简要信息")
public class ExportOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "委托编号")
    private OrderNo no;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "船期")
    private LocalDate shipDate;

    @Schema(description = "相关发票")
    private List<String> invoiceNos;

    @Schema(description = "起运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "总计划数量")
    private Integer totalPlanQuantity;

    @Schema(description = "总到仓数量")
    private Integer totalStockedQuantity;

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

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订舱 ID")
    private Long logisticsAcceptanceId;

    @Schema(description = "状态")
    private ExportOrderStatus status;
}
