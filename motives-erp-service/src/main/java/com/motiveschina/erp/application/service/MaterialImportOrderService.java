package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialImportOrderConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CustomsManager;
import com.motiveschina.erp.application.model.command.AddMaterialImportCommand;
import com.motiveschina.erp.application.model.command.BatchSaveBondedsCommand;
import com.motiveschina.erp.application.model.dto.MaterialImportEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.query.MaterialImportOrderQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.MaterialBatchStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.shipment.material.MaterialImportEntry;
import com.motiveschina.erp.domain.shipment.material.MaterialImportEntryRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrder;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderStatus;
import com.motiveschina.erp.domain.shipment.material.MaterialBonded;
import com.motiveschina.erp.domain.shipment.material.MaterialBondedRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialImport;

import com.motiveschina.erp.domain.shipment.material.MaterialImportRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlImg;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialImportOrderService {

    private final MaterialImportOrderRepository materialImportOrderRepository;
    private final MaterialImportRepository materialImportRepository;
    private final MaterialBondedRepository materialBondedRepository;
    private final MaterialImportEntryRepository materialImportEntryRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyRepository companyRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final CustomsManager customsManager;
    private final MaterialImportOrderConverter materialImportOrderConverter;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final MaterialReceiptConverter materialReceiptConverter;

    // 1. 查询进口单列表
    @Transactional(readOnly = true)
    public Page<MaterialImportOrderDto> query(MaterialImportOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialImportOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(MaterialImportOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(MaterialImportOrder.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialImportOrder.Fields.status), query.getStatus()))
            .getSpec();
        var page = materialImportOrderRepository.findAll(spec, pageable);
        return page.map(materialImportOrderConverter::toDto);
    }

    // 2. 查询进口单详情
    @Transactional(readOnly = true)
    public MaterialImportOrderDto getById(Long id) {
        var materialImportOrder = materialImportOrderRepository.require(id);
        var dto = materialImportOrderConverter.toDto(materialImportOrder);
        // 查询物料进口明细列表
        var materialImports = materialImportRepository.findByMaterialImportOrderId(id);
        dto.setMaterialImports(materialImportOrderConverter.toMaterialImportDtoList(materialImports));
        // 查询进口申报条目列表
        var importEntries = materialImportEntryRepository.findByMaterialImportOrderId(id);
        dto.setImportEntries(materialImportOrderConverter.toMaterialImportEntryDtoList(importEntries));
        return dto;
    }

// 3. 创建进口单
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto create(MaterialImportOrderDto dto) {
        var materialImportOrder = new MaterialImportOrder();
        materialImportOrder.setNo(ServiceUtils.nextNo("IMP"));
        // 规则：往来账户必填
        AssertionUtils.mustNotNull(dto.getCompanyId(), "往来账户必填");
        materialImportOrder.setCompany(companyRepository.require(dto.getCompanyId()));
        // 规则：供应商必填
        AssertionUtils.mustNotNull(dto.getSupplierId(), "供应商必填");
        materialImportOrder.setSupplier(supplierRepository.require(dto.getSupplierId()));
        // 规则：币种必填
        AssertionUtils.must(dto.getCurrency() != null && !dto.getCurrency().trim().isEmpty(), "币种必填");
        materialImportOrder.setCurrency(dto.getCurrency());
        // 规则：进口单只支持物料类型
        AssertionUtils.must(dto.getGoodType() == null || dto.getGoodType() == GoodType.MATERIAL,
            "进口单只支持物料类型");
        materialImportOrder.setGoodType(GoodType.MATERIAL);
        materialImportOrder.setRemark(dto.getRemark());
        materialImportOrder.calculateSummary();
        materialImportOrderRepository.save(materialImportOrder);
        return materialImportOrderConverter.toDto(materialImportOrder);
    }

    // 4. 编辑进口单
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto update(Long id, MaterialImportOrderDto dto) {
        var materialImportOrder = materialImportOrderRepository.require(id);
        AssertionUtils.must(materialImportOrder.isDraft(), "只有草稿可编辑");
        // 规则：往来账户不可修改
        AssertionUtils.must(dto.getCompanyId() == null ||
            dto.getCompanyId().equals(materialImportOrder.getCompany().getId()),
            "往来账户不可修改");
        // 规则：供应商不可修改
        AssertionUtils.must(dto.getSupplierId() == null ||
            dto.getSupplierId().equals(materialImportOrder.getSupplier().getId()),
            "供应商不可修改");
        // 规则：币种不可修改
        AssertionUtils.must(dto.getCurrency() == null ||
            dto.getCurrency().equals(materialImportOrder.getCurrency()),
            "币种不可修改");
        // 规则：进口单只支持物料类型
        AssertionUtils.must(dto.getGoodType() == null || dto.getGoodType() == GoodType.MATERIAL,
            "进口单只支持物料类型");
        materialImportOrder.setGoodType(GoodType.MATERIAL);
        materialImportOrder.setRemark(dto.getRemark());
        materialImportOrderRepository.save(materialImportOrder);
        return materialImportOrderConverter.toDto(materialImportOrder);
    }

    // 5. 提交进口单
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto submit(Long id) {
        var materialImportOrder = materialImportOrderRepository.require(id);
        materialImportOrder.submit();
        materialImportOrderRepository.save(materialImportOrder);
        return getById(id);
    }

    // 6. 完成进口单
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto complete(Long id) {
        var materialImportOrder = materialImportOrderRepository.require(id);
        // 规则：所有物料必须全部分配完毕才能完成
        validateAllMaterialsAllocated(materialImportOrder);
        // 规则：手册容量校验：已完成保税数量 + 本单分配 ≤ 手册备案数量
        validateHandbookCapacity(materialImportOrder);

        materialImportOrder.complete();
        materialImportOrderRepository.save(materialImportOrder);

        // 1. 手册核扣（幂等重算：完成后再 SUM，此时本单已是 COMPLETED）
        var handbooks = materialBondedRepository.findDistinctEmlHeadsByImportOrderId(id);
        for (var handbook : handbooks) {
            customsManager.recalculateHandbookUsage(handbook);
            sasNptsEmlHeadRepository.save(handbook);
        }

        return getById(id);
    }

    // 7. 撤销进口单（已提交→草稿，已完成→已提交）
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto revoke(Long id) {
        var materialImportOrder = materialImportOrderRepository.require(id);

        materialImportOrder.revoke();
        materialImportOrderRepository.save(materialImportOrder);

        // 手册核扣（幂等重算：撤销后再 SUM，本单不再满足 COMPLETED）
        var handbooks = materialBondedRepository.findDistinctEmlHeadsByImportOrderId(id);
        for (var handbook : handbooks) {
            customsManager.recalculateHandbookUsage(handbook);
            sasNptsEmlHeadRepository.save(handbook);
        }

        return getById(id);
    }

    // 8. 删除进口单
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var materialImportOrder = materialImportOrderRepository.require(id);
        AssertionUtils.must(materialImportOrder.canDelete(), "只有草稿可删除");
        // 删除物料进口明细和保税物料
        var materialImports = materialImportRepository.findByMaterialImportOrderId(id);
        for (var materialImport : materialImports) {
            var materialBondeds = materialBondedRepository.findByMaterialImportId(materialImport.getId());
            materialBondedRepository.deleteAll(materialBondeds);
        }
        materialImportRepository.deleteAll(materialImports);
        materialImportOrderRepository.delete(materialImportOrder);
    }

    // 9. 新增物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportDto addMaterialImport(Long materialImportOrderId, MaterialImportDto dto) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isDraft(), "只有草稿可添加物料进口明细");
        var materialImport = new MaterialImport();
        materialImport.setMaterialImportOrder( materialImportOrder);
        setMaterialImportFields(materialImport, dto);
        materialImportRepository.save(materialImport);
        materialImportOrder.calculateSummary();
        materialImportOrderRepository.save(materialImportOrder);

        return materialImportOrderConverter.toMaterialImportDto(materialImport);
    }

    // 10. 编辑物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportDto updateMaterialImport(Long materialImportOrderId, Long materialImportId, MaterialImportDto dto) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isDraft(), "只有草稿可编辑物料进口明细");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrderId), "物料进口明细不属于该进口单");
        setMaterialImportFields(materialImport, dto);
        materialImportRepository.save(materialImport);
        materialImportOrder.calculateSummary();
        materialImportOrderRepository.save(materialImportOrder);

        return materialImportOrderConverter.toMaterialImportDto(materialImport);
    }

    // 11. 删除物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterialImport(Long materialImportOrderId, Long materialImportId) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isDraft(), "只有草稿可删除物料进口明细");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrderId), "物料进口明细不属于该进口单");
        // 规则：删除保税物料
        var materialBondeds = materialBondedRepository.findByMaterialImportId(materialImportId);
        materialBondedRepository.deleteAll(materialBondeds);
        // 规则：删除物料进口明细
        materialImportRepository.delete(materialImport);
        materialImportOrder.getMaterialImports().remove(materialImport);
        materialImportOrder.calculateSummary();
        materialImportOrderRepository.save(materialImportOrder);
        // 新增：重新计算进口申报条目
        recalculateImportEntries(materialImportOrderId);
    }

    // 12. 新增保税物料
    @Transactional(rollbackFor = Exception.class)
    public MaterialBondedDto addMaterialBonded(Long materialImportOrderId, Long materialImportId, MaterialBondedDto dto) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isSubmitted(), "只有已提交可添加保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrderId), "物料进口明细不属于该进口单");
        // 规则：保税数量总和不能超过进口数量
        validateBondedQtyNotExceedImportQty(materialImport, dto.getBondedQty());
        var materialBonded = new MaterialBonded();
        materialBonded.setMaterialImport(materialImport);
        setMaterialBondedFields(materialBonded, dto);
        materialBondedRepository.save(materialBonded);
        // 新增：重新计算进口申报条目
        recalculateImportEntries(materialImportOrderId);
        return materialImportOrderConverter.toMaterialBondedDto(materialBonded);
    }

    // 13. 编辑保税物料
    @Transactional(rollbackFor = Exception.class)
    public MaterialBondedDto updateMaterialBonded(Long materialImportOrderId, Long materialImportId, Long bondedId, MaterialBondedDto dto) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isSubmitted(), "只有已提交可编辑保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrderId), "物料进口明细不属于该进口单");
        var materialBonded = materialBondedRepository.require(bondedId);
        AssertionUtils.must(materialBonded.getMaterialImport().getId().equals(materialImportId), "保税物料不属于该物料进口明细");
        // 规则：保税数量总和不能超过进口数量（排除当前记录）
        if (dto.getBondedQty() != null) {
            var otherBondedQty = materialBondedRepository.findByMaterialImportId(materialImportId).stream()
                .filter(b -> !b.getId().equals(bondedId))
                .map(MaterialBonded::getBondedQty)
                .filter(q -> q != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var newTotal = otherBondedQty.add(dto.getBondedQty());
            AssertionUtils.must(
                newTotal.compareTo(materialImport.getImportQty()) <= 0,
                "保税数量总和(" + newTotal + ")超过进口数量(" + materialImport.getImportQty() + ")"
            );
        }
        setMaterialBondedFields(materialBonded, dto);
        materialBondedRepository.save(materialBonded);
        // 新增：重新计算进口申报条目
        recalculateImportEntries(materialImportOrderId);
        return materialImportOrderConverter.toMaterialBondedDto(materialBonded);
    }

    // 14. 删除保税物料
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterialBonded(Long materialImportOrderId, Long materialImportId, Long bondedId) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isSubmitted(), "只有已提交可删除保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrderId), "物料进口明细不属于该进口单");
        var materialBonded = materialBondedRepository.require(bondedId);
        AssertionUtils.must(materialBonded.getMaterialImport().getId().equals(materialImportId), "保税物料不属于该物料进口明细");
        // 规则：删除保税物料
        materialBondedRepository.delete(materialBonded);
        // 新增：重新计算进口申报条目
        recalculateImportEntries(materialImportOrderId);
    }

    // 设置物料进口明细字段
    private void setMaterialImportFields(MaterialImport materialImport, MaterialImportDto dto) {
        if (dto.getPurchaseScheduleId() != null) {
            materialImport.setPurchaseSchedule(purchaseScheduleRepository.require(dto.getPurchaseScheduleId()));
        }
        if (dto.getMaterialId() != null) {
            materialImport.setMaterial(materialRepository.require(dto.getMaterialId()));
        }
        if (dto.getSupplierId() != null) {
            materialImport.setSupplier(supplierRepository.require(dto.getSupplierId()));
        }
        if (dto.getReceiveFactoryId() != null) {
            materialImport.setReceiveFactory(factoryRepository.require(dto.getReceiveFactoryId()));
        }
        if (dto.getCompanyId() != null) {
            materialImport.setCompany(companyRepository.require(dto.getCompanyId()));
        }
        materialImport.setImportQty(dto.getImportQty());
        materialImport.setPackagingMethod(dto.getPackagingMethod());
        materialImport.setPurchaseCurrency(dto.getPurchaseCurrency());
        materialImport.setContractUnitPrice(dto.getContractUnitPrice());
    }

    // 设置保税物料字段
    private void setMaterialBondedFields(MaterialBonded materialBonded, MaterialBondedDto dto) {
        if (dto.getEmlHeadId() != null) {
            materialBonded.setEmlHead(sasNptsEmlHeadRepository.require(dto.getEmlHeadId()));
        }
        materialBonded.setEmlImgNo(dto.getEmlImgNo());
        materialBonded.setBondedQty(dto.getBondedQty());
    }

    // 校验保税数量不超过进口数量
    private void validateBondedQtyNotExceedImportQty(MaterialImport materialImport, BigDecimal newBondedQty) {
        if (newBondedQty == null) return;
        var existingBondedQty = materialBondedRepository.findByMaterialImportId(materialImport.getId()).stream()
            .map(MaterialBonded::getBondedQty)
            .filter(q -> q != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalBondedQty = existingBondedQty.add(newBondedQty);
        AssertionUtils.must(
            totalBondedQty.compareTo(materialImport.getImportQty()) <= 0,
            "保税数量总和(" + totalBondedQty + ")超过进口数量(" + materialImport.getImportQty() + ")"
        );
    }

    // 校验全部物料分配完毕
    private void validateAllMaterialsAllocated(MaterialImportOrder materialImportOrder) {
        var materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrder.getId());
        for (var mi : materialImports) {
            var bondedQty = materialBondedRepository.findByMaterialImportId(mi.getId()).stream()
                .map(MaterialBonded::getBondedQty)
                .filter(q -> q != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            AssertionUtils.must(
                bondedQty.compareTo(mi.getImportQty()) == 0,
                "物料" + mi.getMaterial().getCode() + "未全部分配完毕（已分配" + bondedQty + "/进口" + mi.getImportQty() + "）"
            );
        }
    }

    // 规则：手册容量校验 → 已完成保税数量 + 本单分配 ≤ 手册备案数量
    private void validateHandbookCapacity(MaterialImportOrder materialImportOrder) {
        // 汇总本单各手册项号的保税数量
        Map<Long, Map<Integer, BigDecimal>> pendingByHandbook = new HashMap<>();
        for (var mi : materialImportOrder.getMaterialImports()) {
            for (var bonded : mi.getMaterialBondeds()) {
                if (bonded.getEmlHead() == null || bonded.getEmlImgNo() == null) continue;
                pendingByHandbook
                    .computeIfAbsent(bonded.getEmlHead().getId(), k -> new HashMap<>())
                    .merge(bonded.getEmlImgNo(), bonded.getBondedQty(), BigDecimal::add);
            }
        }
        if (pendingByHandbook.isEmpty()) return;

        for (var entry : pendingByHandbook.entrySet()) {
            Long handbookId = entry.getKey();
            Map<Integer, BigDecimal> pendingMap = entry.getValue();

            // 已完成保税数量 SUM（按项号）
            Map<Integer, BigDecimal> completedMap = new HashMap<>();
            var rows = materialBondedRepository.sumBondedQtyGroupByEmlImgNo(handbookId);
            for (var row : rows) {
                completedMap.put((Integer) row[0], (BigDecimal) row[1]);
            }

            // 读取手册备案数量，逐项比对
            SasNptsEmlHead handbook = sasNptsEmlHeadRepository.require(handbookId);
            for (SasNptsEmlImg img : handbook.getSasNptsEmlImgs()) {
                Integer gdsSeqNo = img.getGdsSeqNo();
                BigDecimal dclQty = img.getDclQty();
                if (gdsSeqNo == null || dclQty == null) continue;

                BigDecimal pending = pendingMap.get(gdsSeqNo);
                if (pending == null) continue;

                BigDecimal completed = completedMap.getOrDefault(gdsSeqNo, BigDecimal.ZERO);
                BigDecimal total = completed.add(pending);
                AssertionUtils.must(total.compareTo(dclQty) <= 0,
                    "手册[" + handbook.getEmlNo() + "]项号[" + gdsSeqNo + "]（" +
                    (img.getGdsNm() != null ? img.getGdsNm() : "") + "）的可进口数量不足：" +
                    "备案" + dclQty + "，已进口" + completed + "，本次分配" + pending +
                    "，超出" + total.subtract(dclQty));
            }
        }
    }

    // 15. 批量保存保税物料分配
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto batchSaveBondeds(BatchSaveBondedsCommand command) {
        var materialImportOrder = materialImportOrderRepository.require(command.getImportOrderId());
        AssertionUtils.must(materialImportOrder.isSubmitted(), "只有已提交可编辑保税物料");

        if (command.getItems() != null) {
            for (var item : command.getItems()) {
                var materialImport = materialImportRepository.require(item.getMaterialImportId());
                AssertionUtils.must(materialImport.getMaterialImportOrder().getId().equals(materialImportOrder.getId()), "物料进口明细不属于该进口单");

                MaterialBonded bonded;
                if (item.getBondedId() == null) {
                    // 新增
                    bonded = new MaterialBonded();
                    bonded.setMaterialImport(materialImport);
                    setBondedFields(bonded, item);
                    materialBondedRepository.save(bonded);
                } else {
                    // 编辑
                    bonded = materialBondedRepository.require(item.getBondedId());
                    AssertionUtils.must(bonded.getMaterialImport().getId().equals(materialImport.getId()), "保税物料不属于该物料进口明细");
                    // 扣减当前已保存的数量后再校验
                    var otherBondedQty = materialBondedRepository.findByMaterialImportId(materialImport.getId()).stream()
                        .filter(b -> !b.getId().equals(item.getBondedId()))
                        .map(MaterialBonded::getBondedQty)
                        .filter(q -> q != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var newTotal = otherBondedQty.add(item.getBondedQty());
                    AssertionUtils.must(
                        newTotal.compareTo(materialImport.getImportQty()) <= 0,
                        "保税数量总和(" + newTotal + ")超过进口数量(" + materialImport.getImportQty() + ")"
                    );
                    setBondedFields(bonded, item);
                    materialBondedRepository.save(bonded);
                }
            }
        }

        // 新增：重新计算进口申报条目
        recalculateImportEntries(command.getImportOrderId());

        return getById(materialImportOrder.getId());
    }

    private void setBondedFields(MaterialBonded bonded, BatchSaveBondedsCommand.Item item) {
        bonded.setEmlHead(sasNptsEmlHeadRepository.require(item.getEmlHeadId()));
        bonded.setEmlImgNo(item.getEmlImgNo());
        bonded.setBondedQty(item.getBondedQty());
    }

    // 16. 批量新增物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportOrderDto addMaterialImports(Long materialImportOrderId, AddMaterialImportCommand command) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isDraft(), "只有草稿可添加物料进口明细");

        for (var item : command.getItems()) {
            var purchaseSchedule = purchaseScheduleRepository.require(item.getPurchaseScheduleId());
            AssertionUtils.must(
                purchaseSchedule.getStatus() == PurchaseScheduleStatus.CONTRACT_EFFECTIVE,
                "只能选择已签订合同的采购排产"
            );

            var materialImport = new MaterialImport();
materialImport.setMaterialImportOrder(materialImportOrder);
            materialImport.setPurchaseSchedule(purchaseSchedule);

            materialImport.setMaterial(purchaseSchedule.getMaterial());
            materialImport.setSupplier(purchaseSchedule.getSupplier());

            materialImport.setImportQty(item.getImportQty());
            // 规则：币种自动从采购排产继承，不允许前端指定
            materialImport.setContractUnitPrice(item.getContractUnitPrice());
            // 规则：校验币种一致性 - 所有物料明细币种必须等于进口单币种
            AssertionUtils.must(
                purchaseSchedule.getCurrency().equals(materialImportOrder.getCurrency()),
                "采购排产币种(" + purchaseSchedule.getCurrency() + ")与进口单币种(" + materialImportOrder.getCurrency() + ")不一致"
            );

            // 设置公司主体（从采购订单获取）
            AssertionUtils.must(purchaseSchedule.getPurchaseOrder() != null, "采购排产必须关联采购订单");
            AssertionUtils.must(purchaseSchedule.getPurchaseOrder().getCompany() != null, "采购订单必须有公司主体");
            materialImport.setCompany(purchaseSchedule.getPurchaseOrder().getCompany());

            // 设置收货工厂（从物料需求获取）
            AssertionUtils.must(purchaseSchedule.getRequest() != null, "采购排产必须关联物料需求");
            AssertionUtils.must(purchaseSchedule.getRequest().getFactory() != null, "物料需求必须有收货工厂，无法进口");
            materialImport.setReceiveFactory(purchaseSchedule.getRequest().getFactory());

            // 从采购排产继承客户、款式、大货订单（后续复出口到 MaterialExport 时用到）
            materialImport.setCustomer(purchaseSchedule.getCustomer());
            materialImport.setStyle(purchaseSchedule.getStyle());
            materialImport.setBulkOrder(purchaseSchedule.getBulkOrder());

            materialImport.tidy();
            materialImportRepository.save(materialImport);
        }

        materialImportOrder.calculateSummary();
        materialImportOrderRepository.save(materialImportOrder);

        return getById(materialImportOrderId);
    }

    // 16. 查询物料进口明细列表
    @Transactional(readOnly = true)
    public List<MaterialImportDto> listMaterialImports(Long materialImportOrderId) {
        MaterialImportOrder materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        return materialImportOrderConverter.toMaterialImportDtoList(materialImportOrder.getMaterialImports());
    }

    // ==================== MaterialImportEntry 统一计算逻辑 ====================

    // 统一入口：重新计算 MaterialImportOrder 的所有 MaterialImportEntry
    private void recalculateImportEntries(Long materialImportOrderId) {
        // 1. 查询所有 MaterialBonded，按 emlImgId 分组汇总数量和金额
        Map<Long, BigDecimal> emlImgQtyMap = calculateBondedQtyByEmlImg(materialImportOrderId);
        Map<Long, BigDecimal> emlImgAmountMap = calculateBondedAmountByEmlImg(materialImportOrderId);
        Map<Long, SasNptsEmlImg> emlImgMap = collectEmlImgMap(materialImportOrderId);
        Map<Long, String> emlImgCurrencyMap = collectEmlImgCurrencyMap(materialImportOrderId);

        // 2. 查询现有 MaterialImportEntry
        List<MaterialImportEntry> existingEntries = materialImportEntryRepository.findByMaterialImportOrderId(materialImportOrderId);

        // 3. 删除孤立的 MaterialImportEntry（没有对应 MaterialBonded）
        deleteOrphanedEntries(existingEntries, emlImgQtyMap);

        // 4. 创建或更新 MaterialImportEntry（包含币种、单价、金额）
        createOrUpdateEntries(materialImportOrderId, emlImgQtyMap, emlImgAmountMap, emlImgMap, emlImgCurrencyMap, existingEntries);
    }

    // 按手册序号汇总保税数量
    private Map<Long, BigDecimal> calculateBondedQtyByEmlImg(Long materialImportOrderId) {
        List<MaterialImport> materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrderId);

        Map<Long, BigDecimal> result = new HashMap<>();
        for (var mi : materialImports) {
            var bondeds = materialBondedRepository.findByMaterialImportId(mi.getId());
            for (var b : bondeds) {
                if (b.getEmlHead() != null && b.getEmlImgNo() != null) {
                    SasNptsEmlImg emlImg = findEmlImg(b.getEmlHead(), b.getEmlImgNo());
                    if (emlImg != null) {
                        BigDecimal qty = b.getBondedQty() != null ? b.getBondedQty() : BigDecimal.ZERO;
                        result.merge(emlImg.getId(), qty, BigDecimal::add);
                    }
                }
            }
        }
        return result;
    }

    // 按手册序号汇总保税金额（原币）
    private Map<Long, BigDecimal> calculateBondedAmountByEmlImg(Long materialImportOrderId) {
        List<MaterialImport> materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrderId);

        Map<Long, BigDecimal> result = new HashMap<>();
        for (var mi : materialImports) {
            var bondeds = materialBondedRepository.findByMaterialImportId(mi.getId());
            for (var b : bondeds) {
                if (b.getEmlHead() != null && b.getEmlImgNo() != null && b.getBondedQty() != null) {
                    SasNptsEmlImg emlImg = findEmlImg(b.getEmlHead(), b.getEmlImgNo());
                    if (emlImg != null && mi.getContractUnitPrice() != null) {
                        // 公式：保税金额 = 合同单价（原币）× 保税数量
                        BigDecimal amount = mi.getContractUnitPrice().multiply(b.getBondedQty());
                        result.merge(emlImg.getId(), amount, BigDecimal::add);
                    }
                }
            }
        }
        return result;
    }

    // 收集每个 emlImg 对应的原币种
    private Map<Long, String> collectEmlImgCurrencyMap(Long materialImportOrderId) {
        List<MaterialImport> materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrderId);

        Map<Long, String> result = new HashMap<>();
        for (var mi : materialImports) {
            var bondeds = materialBondedRepository.findByMaterialImportId(mi.getId());
            for (var b : bondeds) {
                if (b.getEmlHead() != null && b.getEmlImgNo() != null && mi.getPurchaseCurrency() != null) {
                    SasNptsEmlImg emlImg = findEmlImg(b.getEmlHead(), b.getEmlImgNo());
                    if (emlImg != null && !result.containsKey(emlImg.getId())) {
                        result.put(emlImg.getId(), mi.getPurchaseCurrency());
                    }
                }
            }
        }
        return result;
    }

    // 收集所有 emlImg 映射
    private Map<Long, SasNptsEmlImg> collectEmlImgMap(Long materialImportOrderId) {
        List<MaterialImport> materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrderId);

        Map<Long, SasNptsEmlImg> result = new HashMap<>();
        for (var mi : materialImports) {
            var bondeds = materialBondedRepository.findByMaterialImportId(mi.getId());
            for (var b : bondeds) {
                if (b.getEmlHead() != null && b.getEmlImgNo() != null) {
                    SasNptsEmlImg emlImg = findEmlImg(b.getEmlHead(), b.getEmlImgNo());
                    if (emlImg != null && !result.containsKey(emlImg.getId())) {
                        result.put(emlImg.getId(), emlImg);
                    }
                }
            }
        }
        return result;
    }

    // 删除孤立的 MaterialImportEntry
    private void deleteOrphanedEntries(List<MaterialImportEntry> entries, Map<Long, BigDecimal> emlImgQtyMap) {
        for (var entry : entries) {
            if (!emlImgQtyMap.containsKey(entry.getEmlImg().getId())) {
                materialImportEntryRepository.delete(entry);
            }
        }
    }

    // 创建或更新 MaterialImportEntry
    private void createOrUpdateEntries(Long materialImportOrderId,
                                         Map<Long, BigDecimal> emlImgQtyMap,
                                         Map<Long, BigDecimal> emlImgAmountMap,
                                         Map<Long, SasNptsEmlImg> emlImgMap,
                                         Map<Long, String> emlImgCurrencyMap,
                                         List<MaterialImportEntry> existingEntries) {
        MaterialImportOrder materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        Map<Long, MaterialImportEntry> entryMap = existingEntries.stream()
            .collect(Collectors.toMap(e -> e.getEmlImg().getId(), e -> e));

        for (var entry : emlImgQtyMap.entrySet()) {
            Long emlImgId = entry.getKey();
            BigDecimal totalQty = entry.getValue();
            BigDecimal totalAmount = emlImgAmountMap.getOrDefault(emlImgId, BigDecimal.ZERO);
            String currency = emlImgCurrencyMap.get(emlImgId);

            MaterialImportEntry materialImportEntry = entryMap.get(emlImgId);
            if (materialImportEntry == null) {
                // 创建新 MaterialImportEntry
                materialImportEntry = new MaterialImportEntry();
                materialImportEntry.setMaterialImportOrder(materialImportOrder);
                materialImportEntry.setEmlImg(emlImgMap.get(emlImgId));
            }

            // 设置汇总数据
            materialImportEntry.setBondedQty(totalQty);
            materialImportEntry.setCurrency(currency);

            // 设置申报总价默认值（用户后续可调整）
            // 注释：汇总金额仅作为默认值，用户需手工调整申报总价
            materialImportEntry.setTotalAmount(totalAmount);

            // 删除：不再自动反算申报单价，等待用户输入申报总价后反算

            materialImportEntryRepository.save(materialImportEntry);
        }
    }

    // 查找电子手册料件
    private SasNptsEmlImg findEmlImg(SasNptsEmlHead emlHead, Integer emlImgNo) {
        if (emlHead.getSasNptsEmlImgs() == null) {
            return null;
        }
        for (SasNptsEmlImg img : emlHead.getSasNptsEmlImgs()) {
            if (emlImgNo.equals(img.getGdsSeqNo())) {
                return img;
            }
        }
        return null;
    }

    // 调整进口申报条目的申报总价（仅已提交状态可操作）
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportEntryDto updateMaterialImportEntryAmount(Long materialImportOrderId, Long materialImportEntryId, BigDecimal declaredTotalAmount) {
        // 1. 校验进口单状态
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        AssertionUtils.must(materialImportOrder.isSubmitted(), "只有已提交可调整申报总价");

        // 2. 校验申报条目归属
        var materialImportEntry = materialImportEntryRepository.require(materialImportEntryId);
        AssertionUtils.must(materialImportEntry.getMaterialImportOrder().getId().equals(materialImportOrderId), "申报条目不属于该进口单");

        // 3. 设置申报总价
        AssertionUtils.must(declaredTotalAmount != null && declaredTotalAmount.compareTo(BigDecimal.ZERO) > 0, "申报总价必须大于0");
        materialImportEntry.setTotalAmount(declaredTotalAmount);

        // 4. 公式：申报单价 = 申报总价 / 保税数量
        if (materialImportEntry.getBondedQty() != null && materialImportEntry.getBondedQty().compareTo(BigDecimal.ZERO) > 0) {
            materialImportEntry.setUnitPrice(
                declaredTotalAmount.divide(materialImportEntry.getBondedQty(), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            );
        }

        // 5. 保存
        materialImportEntryRepository.save(materialImportEntry);

        return materialImportOrderConverter.toMaterialImportEntryDto(materialImportEntry);
    }

    // ==================== 生成收料单 ====================

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialReceiptDto> generateReceiptsFromImport(Long materialImportOrderId) {
        var materialImportOrder = materialImportOrderRepository.require(materialImportOrderId);
        // 规则：已提交或已完成可生成收料单
        var status = materialImportOrder.getStatus();
        AssertionUtils.must(status == MaterialImportOrderStatus.SUBMITTED || status == MaterialImportOrderStatus.COMPLETED,
            "仅已提交或已完成可生成收料单");

        var materialImports = materialImportRepository.findByMaterialImportOrderId(materialImportOrderId);
        AssertionUtils.must(!materialImports.isEmpty(), "没有物料进口明细，无法生成收料单");

        var existingReceipts = materialReceiptRepository.findByImportOrderId(materialImportOrderId);
        // 规则：已有已生效收料单则拒绝
        AssertionUtils.must(existingReceipts.stream().noneMatch(r -> r.getStatus() == MaterialReceiptStatus.EFFECTIVE),
            "该进口单已存在已生效的收料单，无法重复生成");

        // 规则：已有草稿收料单则补充新物料
        if (!existingReceipts.isEmpty()) {
            return supplementReceipts(materialImports, existingReceipts);
        }

        // 规则：无收料单则新建
        return createReceipts(materialImportOrderId, materialImports);
    }

    // 规则：无收料单时按采购单分组创建收料单
    private List<MaterialReceiptDto> createReceipts(Long materialImportOrderId, List<MaterialImport> materialImports) {
        var groupedByContract = materialImports.stream()
            .filter(mi -> mi.getPurchaseOrder() != null)
            .collect(Collectors.groupingBy(MaterialImport::getPurchaseOrder));

        var receipts = new java.util.ArrayList<MaterialReceipt>();
        for (var entry : groupedByContract.entrySet()) {
            var receipt = buildReceipt(materialImportOrderId, entry.getKey());
            addBatches(receipt, entry.getValue());
            materialReceiptRepository.save(receipt);
            receipts.add(receipt);
        }
        materialImportRepository.saveAll(materialImports);
        return receipts.stream().map(materialReceiptConverter::toDto).toList();
    }

    // 规则：补充已有草稿收料单中尚未纳入的物料进口
    private List<MaterialReceiptDto> supplementReceipts(List<MaterialImport> allImports, List<MaterialReceipt> existingReceipts) {
        var newImports = allImports.stream()
            .filter(mi -> mi.getMaterialBatch() == null)
            .toList();

        if (newImports.isEmpty()) {
            return existingReceipts.stream().map(materialReceiptConverter::toDto).toList();
        }

        var groupedByContract = newImports.stream()
            .filter(mi -> mi.getPurchaseOrder() != null)
            .collect(Collectors.groupingBy(MaterialImport::getPurchaseOrder));

        for (var entry : groupedByContract.entrySet()) {
            var purchaseOrder = entry.getKey();
            var imports = entry.getValue();

            var receipt = existingReceipts.stream()
                .filter(r -> r.getPurchaseOrder() != null && r.getPurchaseOrder().getId().equals(purchaseOrder.getId()))
                .findFirst()
                .orElseGet(() -> {
                    var newReceipt = buildReceipt(newImports.get(0).getMaterialImportOrder().getId(), purchaseOrder);
                    materialReceiptRepository.save(newReceipt);
                    existingReceipts.add(newReceipt);
                    return newReceipt;
                });

            addBatches(receipt, imports);
            materialReceiptRepository.save(receipt);
        }
        materialImportRepository.saveAll(newImports);
        return existingReceipts.stream().map(materialReceiptConverter::toDto).toList();
    }

    // 规则：创建收料单实体并设置基本信息
    private MaterialReceipt buildReceipt(Long materialImportOrderId, PurchaseOrder purchaseOrder) {
        var receipt = new MaterialReceipt();
        receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RECEIPT));
        receipt.setPurchaseOrder(purchaseOrder);
        receipt.setSupplier(purchaseOrder.getSupplier());
        receipt.setCustomer(purchaseOrder.getCustomer());
        receipt.setCompany(purchaseOrder.getCompany());
        receipt.setMaterialCategory(purchaseOrder.getMaterialCategory());
        receipt.setPurpose(purchaseOrder.getPurpose());
        receipt.setStatus(MaterialReceiptStatus.DRAFT);
        receipt.setBatchDate(java.time.LocalDate.now());
        receipt.setImportOrderId(materialImportOrderId);
        return receipt;
    }

    // 规则：将物料进口转为收料单批次明细
    private void addBatches(MaterialReceipt receipt, List<MaterialImport> imports) {
        for (var mi : imports) {
            var schedule = purchaseScheduleRepository.require(mi.getPurchaseSchedule().getId());
            var materialRequest = schedule.getRequest();

            var batch = new MaterialBatch();
            batch.setMaterialImport(mi);
            batch.setMaterialReceipt(receipt);
            batch.setPurchaseSchedule(schedule);
            batch.setPurchaseOrderEntry(schedule.getPurchaseOrderEntry());
            batch.setMaterialRequest(materialRequest);
            if (materialRequest != null) {
                batch.setVasBom(materialRequest.getVasBom());
                batch.setBulkBom(materialRequest.getBulkBom());
                batch.setBulkMaterial(materialRequest.getBulkMaterial());
            }
            batch.setMaterial(mi.getMaterial());
            batch.setSupplier(mi.getSupplier());
            batch.setCustomer(mi.getCustomer());
            batch.setStyle(mi.getStyle());
            batch.setCompany(mi.getCompany());
            batch.setReceiveFactory(mi.getReceiveFactory());
            batch.setBulkOrder(mi.getBulkOrder());
            batch.setExpectedQty(mi.getImportQty());
            batch.setReceiveQty(mi.getImportQty());
            batch.setContractUnitPrice(mi.getContractUnitPrice());
            batch.setPurchaseCurrency(mi.getPurchaseCurrency());
            batch.setPurchaseTaxRate(receipt.getPurchaseOrder().getTaxRate());
            batch.setStatus(MaterialBatchStatus.PENDING);

            receipt.getItems().add(batch);
        }
    }
}
