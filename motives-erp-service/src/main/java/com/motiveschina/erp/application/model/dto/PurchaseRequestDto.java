package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequestStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "物料采购申请单")
public class PurchaseRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Integer version;

    @Schema(description = "采购单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "状态")
    private PurchaseRequestStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "计划工厂ID")
    private Long planFactoryId;

    @Schema(description = "计划工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo planFactory;

    @Schema(description = "计划账册ID")
    private Long planEmlHeadId;

    @Schema(description = "计划账册", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo planEmlHead;

    @Valid
    @Schema(description = "条目列表")
    private List<PurchaseRequestItemDto> items = new ArrayList<>();

    @Schema(description = "总数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalQuantity;

}
