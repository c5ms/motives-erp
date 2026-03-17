package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "大货物料清单")
public class BulkBomDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "物料清单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息")
    private StyleVo style;

    @Schema(description = "订单状态")
    private BulkBomStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "需要采购的数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "已完成的数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal completedQty;

    @Schema(description = "物料需求是否需重新计算", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean mrpDirty;

    @Schema(description = "物料需求最近计算时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime mrpCalculatedAt;

    @Schema(description = "尺码组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomSizeDto> sizes;

    @Schema(description = "颜色组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomColorDto> colors;

    @Schema(description = "PO编号", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomPoDto> pos;

    @Schema(description = "分组列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomGroupDto> groups;

    @Schema(description = "图片列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SysFileVo> images;
}
