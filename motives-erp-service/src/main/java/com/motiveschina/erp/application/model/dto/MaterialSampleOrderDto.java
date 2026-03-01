package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料开发单")
public class MaterialSampleOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "申请单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "物料类别")
    private MaterialCategory category;

    @Schema(description = "申请类别")
    private String applyCategory;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "客户指定物料")
    private Boolean customerDesignatedMaterial;

    @Schema(description = "金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal amount;

    @Schema(description = "数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal quantity;

    @Schema(description = "期望交期")
    private LocalDate expectedDeliveryDate;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "业务备注")
    private String businessRemark;

    @Schema(description = "开发备注")
    private String devRemark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialSampleOrderStatus status;


    @Valid
    @Schema(description = "明细列表")
    private List<MaterialSampleOrderItemDto> items;
}
