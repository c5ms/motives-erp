package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统文件DTO。
 * 
 * 用于前端上传返回和运维管理查询。
 */
@Data
@Schema(description = "系统文件")
public class SysFileDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "业务单据类型")
    private String category;

    @Schema(description = "业务单据ID")
    private Long bizId;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "文件内容哈希值（MD5）")
    private String hash;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "显示名称")
    private String displayName;

}