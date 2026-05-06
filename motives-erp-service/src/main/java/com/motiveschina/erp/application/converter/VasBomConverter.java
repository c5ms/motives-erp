package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.VasBomAction;
import com.motiveschina.erp.application.model.dto.VasBomDto;
import com.motiveschina.erp.application.model.dto.VasBomItemDto;
import com.motiveschina.erp.application.model.dto.VasBomSkuDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.bulk.vas.VasBomSku;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VasBomConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final ActionManager actionManager;

    public VasBomDto toQueryResult(VasBom vasBom) {
        if (vasBom == null) return null;
        var dto = BeanUtil.copyProperties(vasBom, VasBomDto.class, VasBom.Fields.items);
        fillupIds(vasBom, dto);
        dto.setOrderCount(bulkOrderRepository.countByVasBomId(vasBom.getId()));
        dto.setAction(actionManager.getPermission(vasBom, VasBomAction.class));
        return dto;
    }

    public VasBomDto toDto(VasBom vasBom) {
        if (vasBom == null) return null;
        var dto = BeanUtil.copyProperties(vasBom, VasBomDto.class, VasBom.Fields.items);
        fillupIds(vasBom, dto);
        fillupVos(vasBom, dto);
        dto.setAction(actionManager.getPermission(vasBom, VasBomAction.class));
        dto.setItems(CollectionUtils.emptyIfNull(vasBom.getItems()).stream()
            .map(this::toBatchDto)
            .toList());
        dto.setSkus(CollectionUtils.emptyIfNull(vasBom.getSkus()).stream()
            .map(this::toSkuDto)
            .toList());
        return dto;
    }

    public VasBomItemDto toBatchDto(VasBomItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, VasBomItemDto.class);
        dto.setVasBomId(Optional.ofNullable(item.getVasBom()).map(DomainRoot::getId).orElse(null));
        dto.setSkuCode(item.getSkuCode());
        dto.setMaterialId(Optional.ofNullable(item.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(item.getMaterial()).map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        return dto;
    }

    public VasBomSkuDto toSkuDto(VasBomSku sku) {
        if (sku == null) return null;
        var dto = BeanUtil.copyProperties(sku, VasBomSkuDto.class);
        dto.setCode(sku.getCode());
        return dto;
    }

    private void fillupIds(VasBom vasBom, VasBomDto dto) {
        dto.setCustomerId(Optional.ofNullable(vasBom.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(vasBom.getStyle()).map(DomainRoot::getId).orElse(null));
    }

    private void fillupVos(VasBom vasBom, VasBomDto dto) {
        dto.setCustomer(Optional.ofNullable(vasBom.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyle(Optional.ofNullable(vasBom.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
    }
}