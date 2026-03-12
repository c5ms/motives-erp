package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderPurpose;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料采购单")
public class MaterialPurchaseOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "采购单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @NotNull(message = "采购原因不能为空")
    @Schema(description = "采购原因")
    private MaterialPurchaseOrderPurpose purpose;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "计划排产工厂ID")
    private Long planFactoryId;

    @Schema(description = "计划排产工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo planFactory;

    @Schema(description = "计划加贸手册ID")
    private Long planEmlHeadId;

    @Schema(description = "计划加贸手册", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo planEmlHead;

    @Valid
    @Schema(description = "明细列表")
    private List<MaterialPurchaseOrderItemDto> items;


}
