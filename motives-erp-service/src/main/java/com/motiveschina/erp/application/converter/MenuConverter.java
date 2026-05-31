package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.domain.sys.menu.Menu;
import org.springframework.stereotype.Component;

/**
 * 菜单转换器。
 * 负责将 Menu 实体转换为 MenuDto。
 */
@Component
public class MenuConverter {

    public MenuDto toDto(Menu entity) {
        if (entity == null) return null;
        return BeanUtil.copyProperties(entity, MenuDto.class);
    }
}