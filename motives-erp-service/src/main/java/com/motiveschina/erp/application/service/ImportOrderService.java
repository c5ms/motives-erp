package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ImportOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.AddMaterialImportCommand;
import com.motiveschina.erp.application.model.dto.ImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.query.ImportOrderQuery;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.shipment.imp.ImportOrder;
import com.motiveschina.erp.domain.shipment.imp.ImportOrderRepository;
import com.motiveschina.erp.domain.shipment.imp.MaterialBonded;
import com.motiveschina.erp.domain.shipment.imp.MaterialBondedRepository;
import com.motiveschina.erp.domain.shipment.imp.MaterialImport;
import com.motiveschina.erp.domain.shipment.imp.MaterialImportRepository;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHeadRepository;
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

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ImportOrderService {

    private final ImportOrderRepository importOrderRepository;
    private final MaterialImportRepository materialImportRepository;
    private final MaterialBondedRepository materialBondedRepository;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final FactoryRepository factoryRepository;
    private final CompanyRepository companyRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ImportOrderConverter importOrderConverter;

    // 1. 查询进口单列表
    @Transactional(readOnly = true)
    public Page<ImportOrderDto> query(ImportOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(ImportOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ImportOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get(ImportOrder.Fields.goodType), query.getGoodType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ImportOrder.Fields.status), query.getStatus()))
            .getSpec();
        var page = importOrderRepository.findAll(spec, pageable);
        return page.map(importOrderConverter::toDto);
    }

    // 2. 查询进口单详情
    @Transactional(readOnly = true)
    public ImportOrderDto getById(Long id) {
        var importOrder = importOrderRepository.require(id);
        var dto = importOrderConverter.toDto(importOrder);
        // 查询物料进口明细列表
        var materialImports = materialImportRepository.findByImportOrderId(id);
        dto.setMaterialImports(importOrderConverter.toMaterialImportDtoList(materialImports));
        return dto;
    }

    // 3. 创建进口单
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto create(ImportOrderDto dto) {
        var importOrder = new ImportOrder();
        importOrder.setNo(ServiceUtils.nextNo("IMP"));
        // 规则：往来账户必填
        AssertionUtils.mustNotNull(dto.getCompanyId(), "往来账户必填");
        importOrder.setCompany(companyRepository.require(dto.getCompanyId()));
        // 规则：进口单只支持物料类型
        AssertionUtils.must(dto.getGoodType() == null || dto.getGoodType() == GoodType.MATERIAL, 
            "进口单只支持物料类型");
        importOrder.setGoodType(GoodType.MATERIAL);
        importOrder.setRemark(dto.getRemark());
        importOrder.calculateSummary();
        importOrderRepository.save(importOrder);
        return importOrderConverter.toDto(importOrder);
    }

// 4. 编辑进口单
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto update(Long id, ImportOrderDto dto) {
        var importOrder = importOrderRepository.require(id);
        AssertionUtils.must(importOrder.isDraft(), "只有草稿可编辑");
        // 规则：往来账户不可修改
        AssertionUtils.must(dto.getCompanyId() == null || 
            dto.getCompanyId().equals(importOrder.getCompany().getId()), 
            "往来账户不可修改");
        // 规则：进口单只支持物料类型
        AssertionUtils.must(dto.getGoodType() == null || dto.getGoodType() == GoodType.MATERIAL, 
            "进口单只支持物料类型");
        importOrder.setGoodType(GoodType.MATERIAL);
        importOrder.setRemark(dto.getRemark());
        importOrderRepository.save(importOrder);
        return importOrderConverter.toDto(importOrder);
    }

    // 5. 提交进口单
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto submit(Long id) {
        var importOrder = importOrderRepository.require(id);
        importOrder.submit();
        importOrderRepository.save(importOrder);
        return importOrderConverter.toDto(importOrder);
    }

    // 6. 完成进口单
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto complete(Long id) {
        var importOrder = importOrderRepository.require(id);
        importOrder.complete();
        importOrderRepository.save(importOrder);
        return importOrderConverter.toDto(importOrder);
    }

    // 7. 撤销进口单
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto revoke(Long id) {
        var importOrder = importOrderRepository.require(id);
        importOrder.revoke();
        importOrderRepository.save(importOrder);
        return importOrderConverter.toDto(importOrder);
    }

    // 8. 删除进口单
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var importOrder = importOrderRepository.require(id);
        AssertionUtils.must(importOrder.canDelete(), "只有草稿可删除");
        // 删除物料进口明细和保税物料
        var materialImports = materialImportRepository.findByImportOrderId(id);
        for (var materialImport : materialImports) {
            var materialBondeds = materialBondedRepository.findByMaterialImportId(materialImport.getId());
            materialBondedRepository.deleteAll(materialBondeds);
        }
        materialImportRepository.deleteAll(materialImports);
        importOrderRepository.delete(importOrder);
    }

    // 9. 新增物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportDto addMaterialImport(Long importOrderId, MaterialImportDto dto) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isDraft(), "只有草稿可添加物料进口明细");
        var materialImport = new MaterialImport();
        materialImport.setImportOrder(importOrder);
        setMaterialImportFields(materialImport, dto);
        materialImportRepository.save(materialImport);
        importOrder.calculateSummary();
        importOrderRepository.save(importOrder);

        return importOrderConverter.toMaterialImportDto(materialImport);
    }

    // 10. 编辑物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public MaterialImportDto updateMaterialImport(Long importOrderId, Long materialImportId, MaterialImportDto dto) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isDraft(), "只有草稿可编辑物料进口明细");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getImportOrder().getId().equals(importOrderId), "物料进口明细不属于该进口单");
        setMaterialImportFields(materialImport, dto);
        materialImportRepository.save(materialImport);
        importOrder.calculateSummary();
        importOrderRepository.save(importOrder);

        return importOrderConverter.toMaterialImportDto(materialImport);
    }

    // 11. 删除物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterialImport(Long importOrderId, Long materialImportId) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isDraft(), "只有草稿可删除物料进口明细");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getImportOrder().getId().equals(importOrderId), "物料进口明细不属于该进口单");
        // 删除保税物料
        var materialBondeds = materialBondedRepository.findByMaterialImportId(materialImportId);
        materialBondedRepository.deleteAll(materialBondeds);
        materialImportRepository.delete(materialImport);
        importOrder.getMaterialImports().remove(materialImport);
        importOrder.calculateSummary();
        importOrderRepository.save(importOrder);
    }

    // 12. 新增保税物料
    @Transactional(rollbackFor = Exception.class)
    public MaterialBondedDto addMaterialBonded(Long importOrderId, Long materialImportId, MaterialBondedDto dto) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isSubmitted(), "只有已提交可添加保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getImportOrder().getId().equals(importOrderId), "物料进口明细不属于该进口单");
        var materialBonded = new MaterialBonded();
        materialBonded.setMaterialImport(materialImport);
        setMaterialBondedFields(materialBonded, dto);
        materialBondedRepository.save(materialBonded);
        return importOrderConverter.toMaterialBondedDto(materialBonded);
    }

    // 13. 编辑保税物料
    @Transactional(rollbackFor = Exception.class)
    public MaterialBondedDto updateMaterialBonded(Long importOrderId, Long materialImportId, Long bondedId, MaterialBondedDto dto) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isSubmitted(), "只有已提交可编辑保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getImportOrder().getId().equals(importOrderId), "物料进口明细不属于该进口单");
        var materialBonded = materialBondedRepository.require(bondedId);
        AssertionUtils.must(materialBonded.getMaterialImport().getId().equals(materialImportId), "保税物料不属于该物料进口明细");
        setMaterialBondedFields(materialBonded, dto);
        materialBondedRepository.save(materialBonded);
        return importOrderConverter.toMaterialBondedDto(materialBonded);
    }

    // 14. 删除保税物料
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterialBonded(Long importOrderId, Long materialImportId, Long bondedId) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isSubmitted(), "只有已提交可删除保税物料");
        var materialImport = materialImportRepository.require(materialImportId);
        AssertionUtils.must(materialImport.getImportOrder().getId().equals(importOrderId), "物料进口明细不属于该进口单");
        var materialBonded = materialBondedRepository.require(bondedId);
        AssertionUtils.must(materialBonded.getMaterialImport().getId().equals(materialImportId), "保税物料不属于该物料进口明细");
        materialBondedRepository.delete(materialBonded);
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
        materialImport.setTotalGrossWeight(dto.getTotalGrossWeight());
        materialImport.setTotalNetWeight(dto.getTotalNetWeight());
        materialImport.setTotalVolume(dto.getTotalVolume());
        materialImport.setTotalPackages(dto.getTotalPackages());
        materialImport.setPackagingMethod(dto.getPackagingMethod());
        materialImport.setPurchaseCurrency(dto.getPurchaseCurrency());
        materialImport.setContractUnitPrice(dto.getContractUnitPrice());
        materialImport.setHsCode(dto.getHsCode());
        materialImport.setBrand(dto.getBrand());
        materialImport.setInlandOrigin(dto.getInlandOrigin());
    }

    // 设置保税物料字段
    private void setMaterialBondedFields(MaterialBonded materialBonded, MaterialBondedDto dto) {
        if (dto.getEmlHeadId() != null) {
            materialBonded.setEmlHead(sasNptsEmlHeadRepository.require(dto.getEmlHeadId()));
        }
        materialBonded.setEmlImgNo(dto.getEmlImgNo());
        materialBonded.setBondedQty(dto.getBondedQty());
    }

    // 15. 批量新增物料进口明细
    @Transactional(rollbackFor = Exception.class)
    public ImportOrderDto addMaterialImports(Long importOrderId, AddMaterialImportCommand command) {
        var importOrder = importOrderRepository.require(importOrderId);
        AssertionUtils.must(importOrder.isDraft(), "只有草稿可添加物料进口明细");

        for (var item : command.getItems()) {
            var purchaseSchedule = purchaseScheduleRepository.require(item.getPurchaseScheduleId());
            AssertionUtils.must(
                purchaseSchedule.getStatus() == PurchaseScheduleStatus.CONTRACT_EFFECTIVE,
                "只能选择已签订合同的采购排产"
            );

            var materialImport = new MaterialImport();
            materialImport.setImportOrder(importOrder);
            materialImport.setPurchaseSchedule(purchaseSchedule);

            materialImport.setMaterial(purchaseSchedule.getMaterial());
            materialImport.setSupplier(purchaseSchedule.getSupplier());

            materialImport.setImportQty(item.getImportQty());
            materialImport.setTotalGrossWeight(item.getTotalGrossWeight());
            materialImport.setTotalNetWeight(item.getTotalNetWeight());
            materialImport.setTotalVolume(item.getTotalVolume());
            materialImport.setTotalPackages(item.getTotalPackages());
            materialImport.setPurchaseCurrency(item.getPurchaseCurrency());
            materialImport.setContractUnitPrice(item.getContractUnitPrice());
            materialImport.setHsCode(item.getHsCode());
            materialImport.setBrand(item.getBrand());
            materialImport.setInlandOrigin(item.getInlandOrigin());

            // 设置公司主体（从采购订单获取）
            AssertionUtils.must(purchaseSchedule.getPurchaseOrder() != null, "采购排产必须关联采购订单");
            AssertionUtils.must(purchaseSchedule.getPurchaseOrder().getCompany() != null, "采购订单必须有公司主体");
            materialImport.setCompany(purchaseSchedule.getPurchaseOrder().getCompany());

            // 设置收货工厂（从物料需求获取）
            AssertionUtils.must(purchaseSchedule.getRequest() != null, "采购排产必须关联物料需求");
            AssertionUtils.must(purchaseSchedule.getRequest().getFactory() != null, "物料需求必须有收货工厂，无法进口");
            materialImport.setReceiveFactory(purchaseSchedule.getRequest().getFactory());

            materialImport.tidy();
            materialImportRepository.save(materialImport);
        }

        importOrder.calculateSummary();
        importOrderRepository.save(importOrder);

        return getById(importOrderId);
    }

    // 16. 查询物料进口明细列表
    @Transactional(readOnly = true)
    public List<MaterialImportDto> listMaterialImports(Long importOrderId) {
        ImportOrder importOrder = importOrderRepository.require(importOrderId);
        return importOrderConverter.toMaterialImportDtoList(importOrder.getMaterialImports());
    }
}
