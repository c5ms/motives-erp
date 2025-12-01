package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.application.model.dto.BizDictDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量导入业务字典命令")
public class BizDictBatchImportCommand {

    @NotEmpty(message = "字典项列表不能为空")
    @Schema(description = "字典项列表")
    @Valid
    private List<BizDictDto> items;

    @Schema(description = "是否自动提交", defaultValue = "true")
    private boolean autoSubmit = true;
}

