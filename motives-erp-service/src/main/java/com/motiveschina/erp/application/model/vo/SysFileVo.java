package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 系统文件简单信息VO。
 * 
 * 用于业务实体中关联文件的展示（如合同文件、物料图片）。
 */
@Data
@Schema(description = "系统文件简单信息")
public class SysFileVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "业务分类")
    private String category;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "文件类型")
    private String type;

    @Schema(description = "文件内容哈希值（MD5）")
    private String hash;

    @Schema(description = "原始文件名")
    private String originalName;

}