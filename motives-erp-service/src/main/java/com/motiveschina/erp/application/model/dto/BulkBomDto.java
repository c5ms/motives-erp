package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货物料清单")
public class BulkBomDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "物料清单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    @NotBlank
    private String name;

    @Schema(description = "订单状态")
    private BulkBomStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "尺码组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomSizeDto> sizes;

    @Schema(description = "颜色组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomColorDto> colors;

    @Schema(description = "客户订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomCustomerOrderNoDto> customerOrderNos;

    @Schema(description = "分组列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomGroupDto> groups;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
