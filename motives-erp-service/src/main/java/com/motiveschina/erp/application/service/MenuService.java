package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MenuConverter;
import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.application.model.query.MenuQuery;
import com.motiveschina.erp.domain.sys.menu.Menu;
import com.motiveschina.erp.domain.sys.menu.MenuRepository;
import com.motiveschina.erp.domain.sys.menu.MenuStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 菜单服务。
 * 提供菜单的 CRUD 操作，包括菜单树构建和级联删除。
 */
@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuConverter menuConverter;

    @Transactional(rollbackFor = Exception.class)
    public MenuDto save(MenuDto dto) {
        var menu = Optional.ofNullable(dto.getId()).map(menuRepository::require).orElseGet(Menu::new);
        AssertionUtils.must(menuRepository.findByIdIsNotAndName(dto.getId(), dto.getName()).isEmpty(), "菜单名称已存在");
        menu.setParentId(dto.getParentId());
        menu.setName(dto.getName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setSortOrder(dto.getSortOrder());
        menu.setType(dto.getType());
        menu.setPerms(dto.getPerms());
        menu.setStatus(dto.getStatus() == null ? MenuStatus.ACTIVE : dto.getStatus());
        menu.setRemark(dto.getRemark());
        return menuConverter.toDto(menuRepository.save(menu));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var children = menuRepository.findByParentId(id);
        children.forEach(child -> delete(child.getId()));
        menuRepository.delete(menuRepository.require(id));
    }

    public Optional<MenuDto> getById(Long id) {
        return menuRepository.findById(id).map(menuConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MenuDto> list() {
        return menuRepository.findAll().stream().map(menuConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MenuDto> tree() {
        var all = menuRepository.findAll();
        return buildMenuTree(all);
    }

    @Transactional(readOnly = true)
    public Page<MenuDto> query(MenuQuery query, Pageable pageable) {
        var spec = Specifications.query(Menu.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(Menu.Fields.name), "%" + query.getName() + "%"))
            .and(query.getType() != null, (root, q, b) -> b.equal(root.get(Menu.Fields.type), query.getType()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(Menu.Fields.status), query.getStatus()))
            .getSpec();
        return menuRepository.findAll(spec, pageable).map(menuConverter::toDto);
    }

    private List<MenuDto> buildMenuTree(List<Menu> menus) {
        var dtoList = menus.stream().map(menuConverter::toDto).collect(Collectors.toList());
        Map<Long, List<MenuDto>> parentMap = dtoList.stream()
            .collect(Collectors.groupingBy(dto -> dto.getParentId() == null ? -1L : dto.getParentId()));
        dtoList.forEach(dto -> dto.setChildren(parentMap.getOrDefault(dto.getId(), new ArrayList<>())));
        return dtoList.stream()
            .filter(dto -> dto.getParentId() == null)
            .sorted((a, b) -> {
                Integer orderA = a.getSortOrder() == null ? 0 : a.getSortOrder();
                Integer orderB = b.getSortOrder() == null ? 0 : b.getSortOrder();
                return orderA.compareTo(orderB);
            })
            .collect(Collectors.toList());
    }
}