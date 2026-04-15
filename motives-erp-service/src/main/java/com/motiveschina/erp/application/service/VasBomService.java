package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.converter.VasBomConverter;
import com.motiveschina.erp.application.actions.VasBomAction;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialCalculateResultDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.VasBomDto;
import com.motiveschina.erp.application.model.dto.VasBomSkuDto;
import com.motiveschina.erp.application.model.command.VasBomAddItemCommand;
import com.motiveschina.erp.application.model.command.VasBomClearSkuCommand;
import com.motiveschina.erp.application.model.command.VasBomRemoveItemCommand;
import com.motiveschina.erp.application.model.command.VasBomUpdateItemCommand;
import com.motiveschina.erp.application.model.query.VasBomQuery;
import com.motiveschina.erp.application.manager.MaterialCalculator;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.core.action.ActionManager;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VasBomService {

    private final VasBomRepository vasBomRepository;
    private final VasBomItemRepository vasBomItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;

    private final VasBomConverter vasBomConverter;
    private final BulkOrderConverter bulkOrderConverter;
    private final MaterialRequestConverter materialRequestConverter;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;
    private final MaterialConverter materialConverter;
    private final MaterialCalculator materialCalculator;
    private final ActionManager actionManager;

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto create(VasBomDto dto) {
        AssertionUtils.must(dto.getId() == null, "创建时ID必须为空");

        VasBom vasBom = new VasBom();
        AssertionUtils.must(dto.getCustomerId() != null, "客户ID不能为空");
        AssertionUtils.must(dto.getStyleId() != null, "款式ID不能为空");
        vasBom.setCustomer(customerRepository.require(dto.getCustomerId()));
        vasBom.setStyle(styleRepository.require(dto.getStyleId()));
        vasBom.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_VAS_BOM));
        vasBom.setStatus(VasBomStatus.DRAFT);
        vasBom.setConfigByOrder(false);
        vasBom.setConfigByColor(false);
        vasBom.setConfigBySize(false);

        vasBom.setRemark(dto.getRemark());
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto update(VasBomDto dto) {
        VasBom vasBom = vasBomRepository.require(dto.getId());

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        boolean configChanged = dto.getConfigByOrder() != null
            || dto.getConfigByColor() != null
            || dto.getConfigBySize() != null;

        if (configChanged) {
            AssertionUtils.must(vasBom.canModifyConfig(), "已有物料配置，无法修改SKU维度，请先清空物料配置");

            boolean byOrder = Boolean.TRUE.equals(dto.getConfigByOrder());
            boolean byColor = Boolean.TRUE.equals(dto.getConfigByColor());
            boolean bySize = Boolean.TRUE.equals(dto.getConfigBySize());
            AssertionUtils.must(byOrder || byColor || bySize, "SKU维度至少选择一个");

            vasBom.setConfigByOrder(byOrder);
            vasBom.setConfigByColor(byColor);
            vasBom.setConfigBySize(bySize);

            List<BulkOrder> orders = bulkOrderRepository.findByVasBomId(vasBom.getId());
            vasBom.updateSkus(orders);
        }

        vasBom.setRemark(dto.getRemark());
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        VasBom vasBom = vasBomRepository.require(id);
        AssertionUtils.must(vasBom.getStatus() == VasBomStatus.DRAFT, "非草稿状态不允许删除");
        vasBomRepository.delete(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto submit(Long id) {
        VasBom vasBom = vasBomRepository.require(id);
        vasBom.submit();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(readOnly = true)
    public Optional<VasBomDto> getById(Long id) {
        return vasBomRepository.findById(id).map(vasBomConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<VasBomDto> query(VasBomQuery query, Pageable pageable) {
        var spec = Specifications.query(VasBom.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(VasBom.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(VasBom.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(VasBom.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(VasBom.Fields.status), query.getStatus()))
            .getSpec();
        return vasBomRepository.findAll(spec, pageable).map(vasBomConverter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto addOrders(Long vasBomId, List<Long> orderIds) {
        VasBom vasBom = vasBomRepository.require(vasBomId);

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        List<BulkOrder> orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            AssertionUtils.must(order.getVasBom() == null, "订单[" + order.getNo() + "]已绑定其他VAS清单");
            AssertionUtils.must(order.getCustomer() != null && vasBom.getCustomer() != null
                && Objects.equals(order.getCustomer().getId(), vasBom.getCustomer().getId()), "订单客户不匹配");
            AssertionUtils.must(order.getStyle() != null && vasBom.getStyle() != null
                && Objects.equals(order.getStyle().getId(), vasBom.getStyle().getId()), "订单款式不匹配");
        }
        bulkOrderRepository.bindOrdersToVasBom(orderIds, vasBom);

        List<BulkOrder> allOrders = bulkOrderRepository.findByVasBomId(vasBomId);
        vasBom.updateSkus(allOrders);
        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);

        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto removeOrders(Long vasBomId, List<Long> orderIds) {
        VasBom vasBom = vasBomRepository.require(vasBomId);

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        List<BulkOrder> orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            AssertionUtils.must(!hasPurchasedItems(order), "订单[" + order.getNo() + "]已有物料采购，不可移除");
        }
        bulkOrderRepository.unbindOrdersFromVasBom(orderIds);

        // 重新生成SKU，并清理无效SKU下的物料行（已采购的不允许清理）
        List<BulkOrder> allOrders = bulkOrderRepository.findByVasBomId(vasBomId);
        vasBom.updateSkus(allOrders);

        var validSkuCodes = vasBom.getSkus().stream().map(s -> s.getCode()).collect(Collectors.toSet());
        vasBom.removeInvalidSkuItems(validSkuCodes);

        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(readOnly = true)
    public List<VasBomSkuDto> listSkus(Long vasBomId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);

        List<VasBomItem> items = vasBomItemRepository.findByVasBomId(vasBomId);
        Map<String, List<VasBomItem>> itemMap = items.stream()
            .collect(Collectors.groupingBy(VasBomItem::getSkuCode));

        return Optional.ofNullable(vasBom.getSkus()).orElse(List.of()).stream()
            .map(sku -> toVasBomSkuDto(sku, itemMap.get(sku.getCode())))
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto addItem(VasBomAddItemCommand cmd) {
        VasBom vasBom = vasBomRepository.require(cmd.getVasBomId());

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getAddItem().mustAllow();

        AssertionUtils.must(vasBom.getSkus() != null && vasBom.getSkus().stream()
            .anyMatch(s -> Objects.equals(s.getCode(), cmd.getSkuCode())), "SKU不存在: " + cmd.getSkuCode());

        var existing = vasBomItemRepository.findByVasBomIdAndSkuCodeAndMaterialId(
            vasBom.getId(), cmd.getSkuCode(), cmd.getMaterialId());
        AssertionUtils.must(existing == null, "SKU已配置该物料");

        VasBomItem item = vasBom.createItem();
        item.setSkuCode(cmd.getSkuCode());
        item.setMaterial(materialRepository.require(cmd.getMaterialId()));
        item.setPurpose(cmd.getPurpose());
        item.setQuantity(cmd.getQuantityAsDecimal());
        item.setRemark(cmd.getRemark());

        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto removeItem(VasBomRemoveItemCommand cmd) {
        VasBom vasBom = vasBomRepository.require(cmd.getVasBomId());

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getRemoveItem().mustAllow();

        VasBomItem item = vasBomItemRepository.require(cmd.getVasBomItemId());
        AssertionUtils.must(item.getVasBom() != null && item.getVasBom().hasTheSameId(vasBom), "物料行不属于该VAS清单");
        AssertionUtils.must(item.canDelete(), "已采购的物料需求行不允许删除");

        vasBom.removeItem(item.getId());
        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto updateItem(VasBomUpdateItemCommand cmd) {
        VasBomItem item = vasBomItemRepository.require(cmd.getId());
        VasBom vasBom = item.getVasBom();

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        AssertionUtils.must(item.canModify(), "已采购或已确认的物料不允许修改");

        if (cmd.getMaterialId() != null) {
            item.setMaterial(materialRepository.require(cmd.getMaterialId()));
        }
        item.setPurpose(cmd.getPurpose());
        item.setQuantity(BigDecimal.valueOf(cmd.getQuantity()));
        item.setRemark(cmd.getRemark());
        vasBomItemRepository.save(item);

        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto confirmItem(Long vasBomId, Long itemId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);
        VasBomItem item = vasBomItemRepository.require(itemId);

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        AssertionUtils.must(item.getVasBom() != null && item.getVasBom().hasTheSameId(vasBom), "物料行不属于该VAS清单");
        AssertionUtils.must(item.canConfirm(), "物料未选择或已确认，无法确认");

        item.confirm();
        vasBomItemRepository.save(item);

        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto revokeItem(Long vasBomId, Long itemId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);
        VasBomItem item = vasBomItemRepository.require(itemId);

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        AssertionUtils.must(item.getVasBom() != null && item.getVasBom().hasTheSameId(vasBom), "物料行不属于该VAS清单");
        AssertionUtils.must(item.canRevoke(), "物料已采购或非确认状态，无法撤销");

        item.revoke();
        vasBomItemRepository.save(item);

        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto clearSku(VasBomClearSkuCommand cmd) {
        VasBom vasBom = vasBomRepository.require(cmd.getVasBomId());

        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getClearSku().mustAllow();

        var skuItems = vasBomItemRepository.findByVasBomId(cmd.getVasBomId()).stream()
            .filter(i -> Objects.equals(i.getSkuCode(), cmd.getSkuCode()))
            .toList();

        var purchasedIds = skuItems.stream()
            .filter(i -> Boolean.TRUE.equals(i.getIsPurchased()))
            .map(VasBomItem::getId)
            .toList();
        AssertionUtils.must(purchasedIds.isEmpty(), "已采购的物料需求行不允许删除: " + purchasedIds);

        vasBom.getItems().removeIf(i -> Objects.equals(i.getSkuCode(), cmd.getSkuCode()));
        vasBom.markMrpDirty();
        vasBomRepository.save(vasBom);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialCalculateResultDto calculateMaterialRequest(Long vasBomId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);
        AssertionUtils.must(vasBom.isEffective(), "只有已生效状态才能计算物料需求");

        var result = materialCalculator.calculateVasDemand(vasBom);

        vasBom.markMrpCalculated();
        vasBomRepository.save(vasBom);

        return new MaterialCalculateResultDto(
            vasBomConverter.toDto(vasBom),
            listMaterialRequests(vasBomId),
            listProductionMaterialRequests(vasBomId)
        );
    }

    @Transactional(readOnly = true)
    public List<MaterialRequestDto> listMaterialRequests(Long vasBomId) {
        return materialRequestRepository.findByVasBom_Id(vasBomId)
            .stream()
            .map(materialRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> listProductionMaterialRequests(Long vasBomId) {
        return productionMaterialRequestRepository.findByVasBom_Id(vasBomId)
            .stream()
            .map(productionMaterialRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listBoundOrders(Long vasBomId) {
        return bulkOrderRepository.findByVasBomId(vasBomId).stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listAvailableOrders(Long vasBomId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);
        return bulkOrderRepository.findAvailableOrdersForVasBom(
            vasBom.getCustomer().getId(),
            vasBom.getStyle().getId()
        ).stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    private boolean hasPurchasedItems(BulkOrder order) {
        var vasBom = order.getVasBom();
        if (vasBom == null) {
            return false;
        }
        return vasBom.getItems().stream().anyMatch(item -> Boolean.TRUE.equals(item.getIsPurchased()));
    }

    private VasBomSkuDto toVasBomSkuDto(com.motiveschina.erp.domain.bulk.vas.VasBomSku sku, List<VasBomItem> configuredItems) {
        VasBomSkuDto dto = vasBomConverter.toSkuDto(sku);

        if (configuredItems != null && !configuredItems.isEmpty()) {
            dto.setConfiguredMaterials(configuredItems.stream().map(item -> {
                var m = new VasBomSkuDto.ConfiguredMaterial();
                m.setVasBomItemId(item.getId());
                m.setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null);
                m.setMaterial(item.getMaterial() != null ? materialConverter.toVo(item.getMaterial()) : null);
                m.setStatus(item.getStatus());
                m.setPurpose(item.getPurpose());
                m.setQuantity(item.getQuantity() != null ? item.getQuantity().intValue() : 0);
                m.setIsPurchased(item.getIsPurchased());
                m.setRemark(item.getRemark());
                return m;
            }).toList());
        }

        return dto;
    }
}
