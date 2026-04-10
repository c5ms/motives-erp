package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.actions.VasBomAction;
import com.motiveschina.erp.domain.bulk.vas.VasBomStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "VAS物料清单")
public class VasBomDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "VAS清单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "状态")
    private VasBomStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "按订单维度配置")
    private Boolean configByOrder;

    @Schema(description = "按颜色维度配置")
    private Boolean configByColor;

    @Schema(description = "按尺码维度配置")
    private Boolean configBySize;

    @Schema(description = "物料需求是否需重新计算", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean mrpDirty;

    @Schema(description = "物料需求最近计算时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime mrpCalculatedAt;

    @Schema(description = "SKU列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<VasBomSkuDto> skus;

    @Schema(description = "关联订单数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer orderCount;

    @Schema(description = "物料需求行列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<VasBomItemDto> items;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomAction action;
}