package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "款式简单信息")
public class StyleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "开发款号")
    private String devStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "品名（中）")
    private String productNameCn;

    @Schema(description = "品名（英）")
    private String productNameEn;

    @Schema(description = "成衣单位")
    private String garmentUnit;

    @Schema(description = "款式季节")
    private String styleSeason;

    @Schema(description = "款式年份")
    private Integer styleYear;

    @Schema(description = "款式描述")
    private String styleDescription;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "款式分类")
    private StyleCategory styleCategory;

    @Schema(description = "款式图文件ID")
    private Long styleImageFileId;

    @Schema(description = "状态")
    private StyleStatus status;
}
