package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统文件查询条件")
public class SysFileQuery {

    @Schema(description = "虚拟目录")
    private String directory;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;
}
