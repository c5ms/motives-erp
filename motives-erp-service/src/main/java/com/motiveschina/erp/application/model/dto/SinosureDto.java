package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.SinosureAction;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.shipment.sinosure.SinosureStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "出口险单据")
public class SinosureDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long createBy;

    @Schema(description = "创建人姓名", accessMode = Schema.AccessMode.READ_ONLY)
    private String creator;

    @Schema(description = "创建部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String createDeptName;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "保单编号")
    private String policyNo;

    @Schema(description = "船期离港开始时间")
    private LocalDate departureDateFrom;

    @Schema(description = "船期离港结束时间")
    private LocalDate departureDateTo;

    @Schema(description = "状态")
    private SinosureStatus status;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private SinosureAction action;

    @Schema(description = "关联的成衣走货计划", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SinosureBulkShipmentDto> bulkShipments;
}