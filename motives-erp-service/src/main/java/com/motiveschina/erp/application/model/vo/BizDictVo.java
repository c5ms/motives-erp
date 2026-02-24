package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "业务字典简单信息")
public class BizDictVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Long version;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;

    @Schema(description = "字典代码")
    private String code;

    @Schema(description = "字典名称")
    private String name;

    @Schema(description = "字典值")
    private String value;

    @Schema(description = "排序")
    private Integer sortNum;

    @Schema(description = "父ID")
    private Long parentId;

    @Schema(description = "状态")
    private BizDictStatus status;

    @Schema(description = "备注")
    private String remark;

}