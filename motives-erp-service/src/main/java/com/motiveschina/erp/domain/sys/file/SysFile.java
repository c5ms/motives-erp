package com.motiveschina.erp.domain.sys.file;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 系统文件实体。
 * <p>
 * 职责：管理系统中上传的文件，包括合同、图片、报表等业务文件。
 * <p>
 * 核心概念：
 * - category：业务单据类型（如PurchaseOrder、MaterialReceipt），用于关联业务实体
 * - bizId：业务单据ID，配合category定位具体业务单据
 * - storePath：物理存储路径，由FileStore生成，使用UUID避免冲突
 * - hash：文件内容哈希值，用于完整性校验
 * <p>
 * 使用场景：
 * - 前端上传：通过SysFileService上传，携带category+bizId，立即关联业务单据
 * - 业务生成：业务系统通过FileManager直接存储，关联到业务实体
 */
@Getter
@Setter
@Entity
@FieldNameConstants
@Schema(description = "系统文件")
@Table(name = "sys_file")
public class SysFile extends AbstractDomainRoot {

    @Schema(description = "文件名")
    @Column(name = "name", length = 500)
    private String name;

    @Schema(description = "文件大小（字节）")
    @Column(name = "size")
    private Long size;

    @Schema(description = "扩展名")
    @Column(name = "extension", length = 50)
    private String extension;

    @Schema(description = "业务单据类型（如PurchaseOrder、MaterialReceipt）")
    @Column(name = "category", length = 50)
    private String category;

    @Schema(description = "业务单据ID")
    @Column(name = "biz_id")
    private Long bizId;

    @Schema(description = "内容类型")
    @Column(name = "content_type", length = 500)
    private String contentType;

    @Schema(description = "技术文件类型")
    @Column(name = "type", length = 500)
    private String type;

    @Schema(description = "存储路径")
    @Column(name = "store_path", length = 1024)
    private String storePath;

    @Schema(description = "文件内容哈希值（MD5）")
    @Column(name = "hash", length = 64)
    private String hash;

    @Schema(description = "原始文件名")
    @Column(name = "original_name", length = 500)
    private String originalName;

    @Schema(description = "文件类型（列表级文件管理时使用，如报关单、发票等）")
    @Column(name = "file_type", length = 50)
    private String fileType;

    @Schema(description = "显示名称（用户自定义，便于识别）")
    @Column(name = "display_name", length = 500)
    private String displayName;

}
