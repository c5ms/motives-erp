package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.DingDeptConvertor;
import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.application.model.dto.DingDeptQuery;
import com.motiveschina.erp.domain.common.user.DingDept;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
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

import java.util.List;


@Slf4j
@RestController
@Tag(name = "部门", description = "部门管理接口")
@RequiredArgsConstructor
public class DingDeptController {

    private final DingDeptRepository dingDeptRepository;
    private final DingDeptConvertor dingDeptConvertor;

    @Operation(summary = "查询部门")
    @GetMapping("dept.search")
    public List<DingDeptDto> searchDept(@ParameterObject DingDeptQuery qo) {
        var spec = Specifications.query(DingDept.class)
            .and(StringUtils.isNotBlank(qo.getName()), (root, query, builder) -> builder.like(root.get("name"), "%" + qo.getName() + "%"))
            .getSpec();
           return dingDeptRepository.findAll( spec, Sort.by("deptId").ascending())
               .stream()
               .map(dingDeptConvertor::toDto)
               .toList();
    }

}
