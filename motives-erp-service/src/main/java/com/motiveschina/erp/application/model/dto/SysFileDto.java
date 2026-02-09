package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "系统文件")
public class SysFileDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "文件名")
    private String name;

    @Schema(description = "文件大小")
    private Long size;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "文件根路径")
    private String root;

    @Schema(description = "虚拟目录")
    private String directory;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "存储路径")
    private String storePath;

    @Schema(description = "文件路径")
    private String path;

    @Schema(description = "文件哈希值（MD5）")
    private String hash;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
