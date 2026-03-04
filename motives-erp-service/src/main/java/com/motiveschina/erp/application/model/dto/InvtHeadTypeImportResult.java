package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 核注清单导入结果（支持 Excel / PDF）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "核注清单导入结果")
public class InvtHeadTypeImportResult implements Serializable {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "结果消息")
    private String message;

    @Schema(description = "表头主键ID")
    private Long headId;

    @Schema(description = "明细导入条数")
    private int itemCount;

    public static InvtHeadTypeImportResult ok(Long headId, int itemCount) {
        InvtHeadTypeImportResult r = new InvtHeadTypeImportResult();
        r.setSuccess(true);
        r.setMessage("导入成功");
        r.setHeadId(headId);
        r.setItemCount(itemCount);
        return r;
    }

    public static InvtHeadTypeImportResult fail(String message) {
        InvtHeadTypeImportResult r = new InvtHeadTypeImportResult();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}

