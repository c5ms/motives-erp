package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 系统文件查询条件。
 * 
 * 用于运维管理查询文件。
 */
@Data
@Schema(description = "系统文件查询条件")
public class SysFileQuery {

    @Schema(description = "业务分类")
    private String category;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "扩展名")
    private String extension;

}