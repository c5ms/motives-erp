package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.DingDeptConvertor;
import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.application.model.dto.DingDeptQuery;
import com.motiveschina.erp.application.service.DingDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Slf4j
@RestController
@Tag(name = "部门", description = "部门管理接口")
@RequiredArgsConstructor
public class DingDeptController {

    private final DingDeptConvertor dingDeptConvertor;
    private final DingDeptService dingDeptService;

    @Operation(summary = "查询部门")
    @GetMapping("dept.search")
    public List<DingDeptDto> searchDept(@ParameterObject DingDeptQuery qo,
                                        @ParameterObject @SortDefault(sort = "deptId", direction = Direction.ASC) Sort sort) {
        return dingDeptService.search(qo, sort)
            .stream()
            .map(dingDeptConvertor::toDto)
            .toList();
    }

    @Operation(summary = "查询所有部门列表（树状结构）")
    @GetMapping("dept.list")
    public List<DingDeptDto> list() {
        return dingDeptService.listTree();
    }

    @Operation(summary = "同步所有部门")
    @PostMapping("dept.sync")
    public int sync() {
        return dingDeptService.syncAllDepartments();
    }

}
