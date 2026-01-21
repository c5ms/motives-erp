package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.technic.TechnicManualStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
@Schema(description = "工艺书")
public class TechnicManualDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号")
    private No no;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号")
    private String styleNo;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "工艺描述")
    private String description;

    @Schema(description = "文件列表")
    private List<Long> fileIds;

    @Schema(description = "状态")
    @Builder.Default
    private TechnicManualStatus status = TechnicManualStatus.DRAFT;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

}
