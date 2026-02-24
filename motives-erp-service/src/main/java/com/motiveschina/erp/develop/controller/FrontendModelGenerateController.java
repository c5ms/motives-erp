package com.motiveschina.erp.develop.controller;

import com.motiveschina.erp.develop.service.FrontendModelGenerateService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequiredArgsConstructor
public class FrontendModelGenerateController {

    private final FrontendModelGenerateService service;

    @Value("${erp.develop.frontend-model-dir:}")
    private String frontendModelDirConfig;

    @Operation(summary = "生成前端模型")
    @PostMapping("/dev.frontendModel.generate")
    public FrontendModelGenerateService.FrontendModelGenerateResult generate(
        @Parameter(description = "前端 model 输出目录，默认相对于运行目录查找 motives-erp-ui/src/application/model")
        @RequestParam(required = false) String outputDir) {
        var dir = resolveOutputDir(outputDir);
        return service.generate(dir);
    }

    private Path resolveOutputDir(String outputDir) {
        if (outputDir != null && !outputDir.isBlank()) return Paths.get(outputDir);
        if (frontendModelDirConfig != null && !frontendModelDirConfig.isBlank())
            return Paths.get(frontendModelDirConfig);
        var cwd = Paths.get(System.getProperty("user.dir"));
        var sibling = cwd.resolve("motives-erp-ui").resolve("src").resolve("application").resolve("model");
        if (sibling.toFile().exists()) return sibling;
        var fromService = cwd.getParent().resolve("motives-erp-ui").resolve("src").resolve("application").resolve("model");
        if (fromService.toFile().exists()) return fromService;
        return sibling;
    }
}
