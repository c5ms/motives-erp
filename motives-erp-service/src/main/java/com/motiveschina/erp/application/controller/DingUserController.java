package com.motiveschina.erp.application.controller;


import com.motiveschina.erp.application.converter.DingDeptConvertor;
import com.motiveschina.erp.application.converter.DingUserConvertor;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.service.DingUserService;
import com.motiveschina.erp.domain.common.user.DingDept;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.common.user.DingUserRepository;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.core.Specifications;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Slf4j
@RestController
@Tag(name = "用户", description = "用户管理接口")
@RequiredArgsConstructor
public class DingUserController {

    private final DingUserRepository dingUserRepository;
    private final DingUserConvertor dingUserConvertor;
    private final DingUserService dingUserService;

    @Operation(summary = "查询用户")
    @GetMapping("user.search")
    public List<DingUserDto> searchUser(@ParameterObject DingUserQuery qo) {
        var spec = Specifications.query(DingUser.class)
            .and(StringUtils.isNotBlank(qo.getName()), (root, query, builder) -> builder.like(root.get("name"), "%" + qo.getName() + "%"))
            .and(Objects.nonNull(qo.getDeptId()), (root, query, builder) -> builder.equal(root.get("deptId"), qo.getDeptId()))
            .and(Objects.nonNull(qo.getActive()), (root, query, builder) -> builder.equal(root.get("active"), qo.getActive()))
            .getSpec();
        return dingUserRepository.findAll(spec)
            .stream()
            .map(dingUserConvertor::toDto)
            .toList();
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("user.query")
    public PageResult<DingUserDto> query(@ParameterObject DingUserQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var spec = Specifications.query(DingUser.class)
            .and(Objects.nonNull(query.getDeptId()), (root, query1, builder) -> builder.equal(root.get("deptId"), query.getDeptId()))
            .and(StringUtils.isNotBlank(query.getName()), (root, query1, builder) -> builder.like(root.get("name"), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getActive()), (root, query1, builder) -> builder.equal(root.get("active"), query.getActive()))
            .getSpec();

        var result = dingUserRepository.findAll(spec, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(dingUserConvertor::toDto);
    }

    @Operation(summary = "根据用户id同步用户")
    @GetMapping("user.syncByUserId")
    public Optional<DingUserDto> syncByUserId(@RequestParam("userId") String userId) {
        var user = dingUserService.syncUserByUserId(userId);
        return user.map(dingUserConvertor::toDto);
    }

    @Operation(summary = "根据部门同步用户")
    @GetMapping("user.syncByDeptId")
    public List<DingUserDto> syncByDeptId(@RequestParam("deptId") Long deptId) {
        return dingUserService.syncUserByDept(deptId)
            .stream()
            .map(dingUserConvertor::toDto)
            .toList();
    }

    @Operation(summary = "导入用户Excel文件")
    @PostMapping("user.importExcel")
    public DingUserImportResult importExcel(@RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return new DingUserImportResult(false, "文件不能为空", 0, 0);
            }

            // 验证文件类型
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || (!originalFilename.endsWith(".xlsx") && !originalFilename.endsWith(".xls"))) {
                return new DingUserImportResult(false, "只支持Excel文件(.xlsx或.xls)", 0, 0);
            }

            log.info("开始导入用户Excel文件: {}", originalFilename);

            // 调用服务方法导入Excel
            InputStream inputStream = file.getInputStream();
            List<DingUser> users = dingUserService.syncUserByExcel(inputStream);

            log.info("Excel导入完成，共导入 {} 个用户", users.size());

            return new DingUserImportResult(true, "导入成功", users.size(), 0);

        } catch (Exception e) {
            log.error("导入Excel文件失败", e);
            return new DingUserImportResult(false, "导入失败: " + e.getMessage(), 0, 0);
        }
    }

}
