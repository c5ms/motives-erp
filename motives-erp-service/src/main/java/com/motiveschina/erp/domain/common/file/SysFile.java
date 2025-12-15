package com.motiveschina.erp.domain.common.file;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
@Setter
@Entity
@FieldNameConstants
@Schema(description = "系统文件")
@Table(name = "sys_file")
public class SysFile extends AbstractDomainRoot {
    public  static ErrorCode DIRECTORY_IS_BLANK= SimpleErrorCode.of("DIRECTORY_IS_BLANK","文件存储目录不能为空");

    @Schema(description = "文件名")
    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @Schema(description = "文件大小")
    @Column(name = "size", nullable = false, precision = 3)
    private Long size;

    @Schema(description = "扩展名")
    @Column(name = "extension", nullable = false, length = 50)
    private String extension;

    @Schema(description = "文件根路径")
    @Column(name = "root", length = 100)
    private String root;

    @Schema(description = "虚拟目录")
    @Column(name = "directory", length = 500)
    private String directory;

    @Schema(description = "内容类型")
    @Column(name = "content_type", length = 500)
    private String contentType;

    @Schema(description = "文件类型")
    @Column(name = "type", length = 500)
    private String type;

    @Schema(description = "存储路径")
    @Column(name = "store_path", nullable = false, length = 1024)
    private String storePath;

    @Schema(description = "文件哈希值（MD5）")
    @Column(name = "hash", length = 64)
    private String hash;

    @Schema(description = "原始文件名")
    @Column(name = "original_name", length = 500)
    private String originalName;

    public void setDirectory(String directory) {
        AssertionUtils.must(StringUtils.isNotBlank(directory), SysFile.DIRECTORY_IS_BLANK);

        this.directory = directory;
        if (StringUtils.isBlank(directory) || "/".equals(directory)) {
            this.root = "/";
            this.directory = "/";
            return;
        }
        Path path = Paths.get(directory);
        int nameCount = path.getNameCount();
        if (nameCount > 0) {
            this.root = "/" + path.getName(0);
        } else {
            this.root = "/";
        }
        if (!StringUtils.startsWith(this.directory, "/")) {
            this.directory = "/" + this.directory;
        }
    }

    public void setStorePath(String storePath) {
        this.storePath = storePath;
        if (!StringUtils.startsWith(this.storePath, "/")) {
            this.storePath = "/" + this.storePath;
        }
    }

    public String getPath() {
        return this.getDirectory() + "/" + StringUtils.removeStart(this.getName(), "/");
    }

}
