package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.dto.DingUserImportResult;
import com.motiveschina.erp.application.model.query.DingUserQuery;
import com.motiveschina.erp.application.service.DingUserService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * 用户控制器。
 * 提供用户查询、同步、授权等操作 API。
 */
@Slf4j
@RestController
@Tag(name = "用户", description = "用户管理接口")
@RequiredArgsConstructor
public class DingUserController {

    private final DingUserService dingUserService;

    @Operation(summary = "查询用户")
    @GetMapping("user.search")
    public List<DingUserDto> searchUser(@ParameterObject DingUserQuery qo) {
        return dingUserService.search(qo);
    }

    @Operation(summary = "根据ID获取用户详情")
    @GetMapping("user.getById")
    public Optional<DingUserDto> getById(@RequestParam Long id) {
        return dingUserService.getById(id);
    }

    @Operation(summary = "保存用户功能角色")
    @PostMapping("user.saveUserRoles")
    public void saveUserRoles(@RequestParam Long userId, @RequestBody List<Long> roleIds) {
        dingUserService.saveUserRoles(userId, roleIds);
    }

    @Operation(summary = "保存用户采购职责")
    @PostMapping("user.saveUserPurchasePositions")
    public void saveUserPurchasePositions(@RequestParam Long userId, @RequestBody List<Long> positionIds) {
        dingUserService.saveUserPurchasePositions(userId, positionIds);
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("user.query")
    public PageResult<DingUserDto> query(@ParameterObject DingUserQuery query,
                                         @ParameterObject @PageableDefault(sort = "userId", direction = Sort.Direction.ASC) Pageable pageable) {
        var result = dingUserService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据用户id同步用户")
    @GetMapping("user.syncByUserId")
    public Optional<DingUserDto> syncByUserId(@RequestParam("userId") String userId) {
        return dingUserService.syncUserByUserId(userId);
    }

    @Operation(summary = "根据部门同步用户")
    @GetMapping("user.syncByDeptId")
    public List<DingUserDto> syncByDeptId(@RequestParam("deptId") Long deptId) {
        return dingUserService.syncUserByDept(deptId);
    }

    @Operation(summary = "导入用户Excel文件")
    @PostMapping("user.importExcel")
    public DingUserImportResult importExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return new DingUserImportResult(false, "文件不能为空", 0, 0);
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || (!originalFilename.endsWith(".xlsx") && !originalFilename.endsWith(".xls"))) {
                return new DingUserImportResult(false, "只支持Excel文件(.xlsx或.xls)", 0, 0);
            }

            log.info("开始导入用户Excel文件: {}", originalFilename);

            InputStream inputStream = file.getInputStream();
            List<DingUserDto> users = dingUserService.syncUserByExcel(inputStream);

            log.info("Excel导入完成，共导入 {} 个用户", users.size());

            return new DingUserImportResult(true, "导入成功", users.size(), 0);

        } catch (Exception e) {
            log.error("导入Excel文件失败", e);
            return new DingUserImportResult(false, "导入失败: " + e.getMessage(), 0, 0);
        }
    }
}