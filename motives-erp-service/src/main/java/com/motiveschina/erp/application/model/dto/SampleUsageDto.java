package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.develop.usage.SampleUsagePurpose;
import com.motiveschina.erp.domain.develop.usage.SampleUsageStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "样衣领用单")
public class SampleUsageDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "领用单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotNull(message = "款式不能为空")
    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "领用用途")
    private SampleUsagePurpose purpose;

    @Schema(description = "去向")
    private String destination;

    @Schema(description = "领用日期")
    private LocalDate issueDate;

    @Schema(description = "状态")
    private SampleUsageStatus status = SampleUsageStatus.DRAFT;

    @Schema(description = "备注")
    private String remark;


}
