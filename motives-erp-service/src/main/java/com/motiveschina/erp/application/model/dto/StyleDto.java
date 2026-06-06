package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "款式")
public class StyleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Size(max = 100)
    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Size(max = 100)
    @Schema(description = "开发款号")
    private String devStyleNo;

    @NotBlank(message = "款式季节不能为空")
    @Size(max = 50)
    @Schema(description = "款式季节")
    private String styleSeason;

    @NotNull(message = "款式年份不能为空")
    @Schema(description = "款式年份")
    private Integer styleYear;

    @NotBlank(message = "款名不能为空")
    @Size(max = 200)
    @Schema(description = "款名")
    private String styleName;

    @Size(max = 200)
    @Schema(description = "品名（中）")
    private String productNameCn;

    @Size(max = 200)
    @Schema(description = "品名（英）")
    private String productNameEn;

    @Size(max = 20)
    @Schema(description = "成衣单位")
    private String garmentUnit;

    @NotNull(message = "款式分类不能为空")
    @Schema(description = "款式分类")
    private StyleCategory styleCategory;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleStatus status;

    @Size(max = 500)
    @Schema(description = "款式描述")
    private String styleDescription;

    @Size(max = 2000)
    @Schema(description = "备注说明")
    private String remark;

    @Size(max = 50)
    @Schema(description = "HS编码")
    private String hsCode;

    @Size(max = 500)
    @Schema(description = "规格型号描述")
    private String gdsModelDesc;

    @Size(max = 20)
    @Schema(description = "海关单位")
    private String customsUnit;

    @Size(max = 50)
    @Schema(description = "境内货源地")
    private String domesticSource;

    @Schema(description = "款式图文件ID")
    private Long styleImageFileId;

    @Schema(description = "款式图文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo styleImageFile;
}
