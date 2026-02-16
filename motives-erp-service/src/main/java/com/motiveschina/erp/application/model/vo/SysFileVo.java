package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "系统文件简单信息")
public class SysFileVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "文件路径")
    private String path;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "文件大小")
    private Long size;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "存储路径")
    private String storePath;
}

