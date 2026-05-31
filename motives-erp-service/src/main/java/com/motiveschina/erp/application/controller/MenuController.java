package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.application.model.query.MenuQuery;
import com.motiveschina.erp.application.service.MenuService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "菜单", description = "菜单列表与 CRUD，用于系统菜单管理")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @Operation(summary = "菜单列表（平铺）")
    @GetMapping("menu.list")
    public List<MenuDto> list() {
        return menuService.list();
    }

    @Operation(summary = "菜单树")
    @GetMapping("menu.tree")
    public List<MenuDto> tree() {
        return menuService.tree();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("menu.getById")
    public Optional<MenuDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return menuService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("menu.query")
    public PageResult<MenuDto> query(@ParameterObject MenuQuery query,
                                     @ParameterObject @PageableDefault(sort = "sortOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        var result = menuService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("menu.save")
    public MenuDto save(@Valid @RequestBody MenuDto dto) {
        return menuService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("menu.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        menuService.delete(id);
    }
}