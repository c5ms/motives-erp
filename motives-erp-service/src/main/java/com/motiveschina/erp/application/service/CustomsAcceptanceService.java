package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.ProfitManager;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialCustomsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.CustomsAcceptanceQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.shipment.customs.*;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import com.motiveschina.erp.domain.shipment.singwindow.CusDeclareHeadRepository;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomsAcceptanceService {

    private final CustomsAcceptanceRepository customsAcceptanceRepository;
    private final CustomsAcceptanceFileRepository customsAcceptanceFileRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final CusDeclareHeadRepository cusDeclareHeadRepository;
    private final MaterialRepository materialRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final CustomsAcceptanceConverter customsAcceptanceConverter;
    private final CustomsAcceptanceFileConverter customsAcceptanceFileConverter;
    private final CusDeclareHeadConverter cusDeclareHeadConverter;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final MaterialConverter materialConverter;
    private final CustomsAcceptanceDocumentBuilder customsAcceptanceDocumentBuilder;
    private final CustomsAcceptanceExportAggregator customsAcceptanceExportAggregator;
    private final CustomsAcceptanceExcelFiller customsAcceptanceExcelFiller;
    private final LedgerManager ledgerManager;
    private final ProfitManager profitManager;

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto create(CustomsAcceptanceDto dto) {
        var acceptance = new CustomsAcceptance();
        acceptance.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_ACCEPTANCE));
        acceptance.setCustomer(customerRepository.require(dto.getCustomerId()));
        acceptance.setGoodType(dto.getGoodType() != null ? dto.getGoodType() : GoodType.BULK);
        acceptance.setCustomsType(dto.getCustomsType() != null ? dto.getCustomsType() : CustomsType.EXPORT);
        acceptance.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        acceptance.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        acceptance.setCurrency(dto.getCurrency());
        acceptance.setPortOfLoading(dto.getPortOfLoading());
        acceptance.setPortOfDestination(dto.getPortOfDestination());
        acceptance.setRemark(dto.getRemark());
        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto save(CustomsAcceptanceDto dto) {
        var acceptance = Optional.ofNullable(dto.getId())
            .map(customsAcceptanceRepository::require)
            .orElseGet(CustomsAcceptance::new);
        if (acceptance.isNew()) {
            acceptance.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_ACCEPTANCE));
        } else {
            AssertionUtils.must(acceptance.getStatus() == CustomsAcceptanceStatus.DRAFT, "已生效的关务受理不允许修改");
        }
        acceptance.setCustomer(customerRepository.require(dto.getCustomerId()));
        acceptance.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        acceptance.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        acceptance.setGoodType(dto.getGoodType());
        acceptance.setCustomsType(dto.getCustomsType());
        acceptance.setCurrency(dto.getCurrency());
        acceptance.setPortOfLoading(dto.getPortOfLoading());
        acceptance.setPortOfDestination(dto.getPortOfDestination());
        acceptance.setRemark(dto.getRemark());
        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(readOnly = true)
    public CustomsAcceptanceDto getById(Long id) {
        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.require(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomsAcceptanceDto> query(CustomsAcceptanceQuery query, Pageable pageable) {
        var spec = Specifications.query(CustomsAcceptance.class)
            .and(query.getCustomerId() != null, (root, q, cb) -> cb.equal(root.get(CustomsAcceptance.Fields.customer), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, cb) -> cb.like(root.get(CustomsAcceptance.Fields.invoiceNos), "%" + query.getInvoiceNo() + "%"))
            .and(query.getGoodType() != null, (root, q, cb) -> cb.equal(root.get(CustomsAcceptance.Fields.goodType), query.getGoodType()))
            .and(query.getCustomsType() != null, (root, q, cb) -> cb.equal(root.get(CustomsAcceptance.Fields.customsType), query.getCustomsType()))
            .and(query.getStatus() != null, (root, q, cb) -> cb.equal(root.get(CustomsAcceptance.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getPortOfLoading()), (root, q, cb) -> cb.like(root.get(CustomsAcceptance.Fields.portOfLoading), "%" + query.getPortOfLoading() + "%"))
            .and(StringUtils.isNotBlank(query.getPortOfDestination()), (root, q, cb) -> cb.like(root.get(CustomsAcceptance.Fields.portOfDestination), "%" + query.getPortOfDestination() + "%"))
            .and(query.getCreateAtStart() != null, (root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(query.getCreateAtEnd() != null, (root, q, cb) -> cb.lessThanOrEqualTo(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .getSpec();
        return customsAcceptanceRepository.findAll(spec, pageable)
            .map(customsAcceptanceConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto addShipmentOrders(Long acceptanceId, List<Long> shipmentOrderIds) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(acceptance.getStatus() == CustomsAcceptanceStatus.DRAFT, "只有草稿状态可添加出运委托");
        AssertionUtils.mustNotNull(acceptance.getPortOfLoading(), "关务受理起运港未填写");
        AssertionUtils.mustNotNull(acceptance.getPortOfDestination(), "关务受理目的港未填写");

        if (shipmentOrderIds == null || shipmentOrderIds.isEmpty()) {
            return customsAcceptanceConverter.toDto(acceptance);
        }

        for (Long orderId : shipmentOrderIds) {
            var order = shipmentOrderRepository.findById(orderId).orElse(null);
            if (order == null) continue;

            AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.EFFECTIVE, "委托未生效，不可添加到关务受理");
            AssertionUtils.must(order.getCustomsProgress() == CustomsProgress.PENDING, "委托报关状态已非待分配，不可重复添加");
            AssertionUtils.mustHasTheSameId(order.getCustomer(), acceptance.getCustomer(), "委托客户与关务受理客户不一致");
            AssertionUtils.must(order.getGoodType() == acceptance.getGoodType(), "委托货物类型与关务受理不一致");
            AssertionUtils.must(order.getCustomsType() == acceptance.getCustomsType(), "委托报关类型与关务受理不一致");

            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
            for (var ship : bulkShipments) {
                ship.setCustomsAcceptanceId(acceptanceId);
            }
            bulkShipmentRepository.saveAll(bulkShipments);

            List<MaterialShipment> materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
            for (var ship : materialShipments) {
                ship.setCustomsAcceptanceId(acceptanceId);
            }
            materialShipmentRepository.saveAll(materialShipments);

            // 规则：同步设置 MaterialBatch.customsProgress = ONGOING
            for (var ship : materialShipments) {
                var batch = ship.getMaterialBatch();
                if (batch != null) {
                    batch.setCustomsProgress(CustomsProgress.ONGOING);
                    materialBatchRepository.save(batch);
                }
            }

            order.assignToCustomsAcceptance(acceptanceId);
            shipmentOrderRepository.save(order);
        }

        var orders = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        acceptance.updateFromRequests(orders);

        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto removeShipmentOrder(Long acceptanceId, Long orderId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(acceptance.getStatus() == CustomsAcceptanceStatus.DRAFT, "只有草稿可移除委托");

        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(
            Objects.equals(order.getCustomsAcceptanceId(), acceptanceId),
            "委托不属于此关务受理"
        );

        List<BulkShipment> bulkShipments = bulkShipmentRepository.findByShipmentOrderId(orderId);
        for (var ship : bulkShipments) {
            ship.setCustomsAcceptanceId(null);
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        List<MaterialShipment> materialShipments = materialShipmentRepository.findByShipmentOrderId(orderId);
        for (var ship : materialShipments) {
            ship.setCustomsAcceptanceId(null);
        }
        materialShipmentRepository.saveAll(materialShipments);

        // 规则：同步回退 MaterialBatch.customsProgress = NONE
        for (var ship : materialShipments) {
            var batch = ship.getMaterialBatch();
            if (batch != null) {
                batch.setCustomsProgress(CustomsProgress.NONE);
                materialBatchRepository.save(batch);
            }
        }

        order.unassignCustomsAcceptance();
        shipmentOrderRepository.save(order);

        var orders = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        acceptance.updateFromRequests(orders);

        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listBoundShipmentOrders(Long acceptanceId) {
        return shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId).stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentOrderDto> listAvailableShipmentOrders(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.findById(acceptanceId).orElse(null);
        if (acceptance == null || acceptance.getCustomer() == null
            || acceptance.getGoodType() == null || acceptance.getCustomsType() == null) {
            return List.of();
        }
        var requests = shipmentOrderRepository.findAvailableRequestsForCustomsAcceptance(
            acceptance.getCustomer().getId(),
            List.of(ShipmentOrderStatus.EFFECTIVE),
            acceptance.getGoodType(),
            acceptance.getCustomsType(),
            CustomsProgress.PENDING
        );
        return requests.stream()
            .map(shipmentOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long acceptanceId) {
        return bulkShipmentRepository.findByCustomsAcceptanceId(acceptanceId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterialShipments(Long acceptanceId) {
        return materialShipmentRepository.findByCustomsAcceptanceId(acceptanceId).stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto submit(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);

        // 1. 校验成本单完成条件
        validateCostCompletion(acceptanceId);

        acceptance.submit();

        var orders = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        for (var order : orders) {
            order.completeCustoms();
        }

        for (var order : orders) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(order.getId());
            for (var ship : materialShipments) {
                var batch = ship.getMaterialBatch();
                if (batch != null) {
                    batch.setCustomsProgress(CustomsProgress.COMPLETED);
                    materialBatchRepository.save(batch);
                }
            }
        }

        shipmentOrderRepository.saveAll(orders);

        // 3. 规则：物料出口场景创建跨公司台账
        if (acceptance.getGoodType() == GoodType.MATERIAL
            && acceptance.getCustomsType() == CustomsType.EXPORT) {
            ledgerManager.createIntercompanyLedgerForCustomsAcceptance(acceptance);
        }

        // 4. 规则：生成利润账（成衣 + 物料）
        profitManager.generateProfitLedgers(acceptance);

        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsAcceptanceDto revoke(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(acceptance.getStatus() == CustomsAcceptanceStatus.EFFECTIVE, "仅生效状态可撤销");

        // 1. 规则：撤销利润账（成衣 + 物料）
        profitManager.revokeProfitLedgers(acceptance);

        // 2. 规则：物料出口场景撤销跨公司台账
        if (acceptance.getGoodType() == GoodType.MATERIAL
            && acceptance.getCustomsType() == CustomsType.EXPORT) {
            ledgerManager.deleteIntercompanyLedgerForCustomsAcceptance(acceptance);
        }

        acceptance.revoke();

        var orders = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        for (var order : orders) {
            order.uncompleteCustoms();
        }

        for (var order : orders) {
            var materialShipments = materialShipmentRepository.findByShipmentOrderId(order.getId());
            for (var ship : materialShipments) {
                var batch = ship.getMaterialBatch();
                if (batch != null && batch.getCustomsProgress() != CustomsProgress.NA) {
                    batch.setCustomsProgress(CustomsProgress.NONE);
                    materialBatchRepository.save(batch);
                }
            }
        }

        shipmentOrderRepository.saveAll(orders);

        return customsAcceptanceConverter.toDto(customsAcceptanceRepository.save(acceptance));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        AssertionUtils.must(acceptance.getStatus() == CustomsAcceptanceStatus.DRAFT, "仅草稿可删除");

        var orders = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        for (var order : orders) {
            order.unassignCustomsAcceptance();
        }
        shipmentOrderRepository.saveAll(orders);

        customsAcceptanceRepository.delete(acceptance);
    }

    @Transactional(readOnly = true)
    public List<CustomsAcceptancePreviewDto> previewDocuments(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        var requests = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);

        List<CustomsAcceptancePreviewDto> result = new ArrayList<>();
        if (acceptance.getGoodType() == GoodType.MATERIAL) {
            var materialGroups = customsAcceptanceDocumentBuilder.buildMaterialGroups(acceptanceId);
            for (var entry : materialGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsAcceptanceDocumentBuilder.buildFileDtoFromMaterialGroup(group);
                if (dto == null) continue;
                var head = customsAcceptanceDocumentBuilder.buildCusDeclareHeadFromMaterialGroup(acceptance, group, requests);
                var previewDto = new CustomsAcceptancePreviewDto();
                previewDto.setGoodType(GoodType.MATERIAL);
                previewDto.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                previewDto.setGroupSplitLabel(dto.getGroupSplitLabel());
                previewDto.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                previewDto.setInvoiceNo(dto.getInvoiceNo());
                previewDto.setHead(cusDeclareHeadConverter.toDto(head));
                result.add(previewDto);
            }
        } else if (acceptance.getGoodType() == GoodType.BULK) {
            var bulkGroups = customsAcceptanceDocumentBuilder.buildBulkGroups(acceptanceId);
            for (var entry : bulkGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsAcceptanceDocumentBuilder.buildFileDtoFromBulkGroup(group);
                if (dto == null) continue;
                var head = customsAcceptanceDocumentBuilder.buildCusDeclareHeadFromBulkGroup(acceptance, group, requests);
                var previewDto = new CustomsAcceptancePreviewDto();
                previewDto.setGoodType(GoodType.BULK);
                previewDto.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                previewDto.setGroupSplitLabel(dto.getGroupSplitLabel());
                previewDto.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                previewDto.setInvoiceNo(dto.getInvoiceNo());
                previewDto.setHead(cusDeclareHeadConverter.toDto(head));
                result.add(previewDto);
            }
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<CustomsAcceptanceFileDto> generateDocuments(Long acceptanceId) {
        var acceptance = customsAcceptanceRepository.require(acceptanceId);
        var requests = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);

        var existingDocs = customsAcceptanceFileRepository.findByCustomsAcceptanceId(acceptanceId);
        if (!existingDocs.isEmpty()) {
            cusDeclareHeadRepository.deleteAll(existingDocs.stream().map(CustomsAcceptanceFile::getCusDeclareHead).toList());
            customsAcceptanceFileRepository.deleteAll(existingDocs);
        }

        List<CustomsAcceptanceFile> saveList = new ArrayList<>();
        if (acceptance.getGoodType() == GoodType.MATERIAL) {
            var materialGroups = customsAcceptanceDocumentBuilder.buildMaterialGroups(acceptanceId);
            for (var entry : materialGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsAcceptanceDocumentBuilder.buildFileDtoFromMaterialGroup(group);
                if (dto == null) continue;
                var head = customsAcceptanceDocumentBuilder.buildCusDeclareHeadFromMaterialGroup(acceptance, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new CustomsAcceptanceFile();
                entity.setCustomsAcceptance(acceptance);
                acceptance.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        } else if (acceptance.getGoodType() == GoodType.BULK) {
            var bulkGroups = customsAcceptanceDocumentBuilder.buildBulkGroups(acceptanceId);
            for (var entry : bulkGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsAcceptanceDocumentBuilder.buildFileDtoFromBulkGroup(group);
                if (dto == null) continue;
                var head = customsAcceptanceDocumentBuilder.buildCusDeclareHeadFromBulkGroup(acceptance, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new CustomsAcceptanceFile();
                entity.setCustomsAcceptance(acceptance);
                acceptance.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        }
        customsAcceptanceFileRepository.saveAll(saveList);
        return saveList.stream().map(customsAcceptanceFileConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CustomsAcceptanceFileDto> listDocuments(Long acceptanceId) {
        var files = customsAcceptanceFileRepository.findByCustomsAcceptanceId(acceptanceId);
        return files.stream().map(customsAcceptanceFileConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public DocumentExportResult exportDocument(Long fileId) throws IOException {
        var file = customsAcceptanceFileRepository.require(fileId);
        var acceptance = file.getCustomsAcceptance();
        AssertionUtils.must(acceptance != null, "关务受理信息不存在");

        var customsType = acceptance.getCustomsType();
        AssertionUtils.must(customsType != null, "报关类型为空，无法导出单据");

        var dto = getFileForExport(fileId);
        String invNo = dto.getInvoiceNo() != null ? dto.getInvoiceNo().trim() : String.valueOf(fileId);
        byte[] bytes = buildInvoiceExcelBytes(fileId, customsType);
        return new DocumentExportResult("关务受理_" + invNo + ".xlsx", bytes);
    }

    @Transactional(readOnly = true)
    public CustomsAcceptanceFileDto getFileForExport(Long fileId) {
        var file = customsAcceptanceFileRepository.require(fileId);
        var acceptance = file.getCustomsAcceptance();
        AssertionUtils.must(acceptance != null, "关务受理信息不存在，无法导出发票");
        Long acceptanceId = Objects.requireNonNull(acceptance).getId();
        var list = listDocuments(acceptanceId);
        CustomsAcceptanceFileDto dto = list.stream().filter(d -> Objects.equals(d.getGoodType(), file.getGoodType())
                                                                 && Objects.equals(d.getGroupInvoiceNo(), file.getGroupInvoiceNo())
                                                                 && Objects.equals(d.getGroupSplitLabel(), file.getGroupSplitLabel())
                                                                 && Objects.equals(d.getGroupEmlHeadId(), file.getGroupEmlHeadId()))
            .findFirst().orElse(null);
        AssertionUtils.must(dto != null, "未找到对应分组发票数据，请先生成发票或检查出运明细");
        return dto;
    }

    @Transactional(readOnly = true)
    public byte[] buildInvoiceExcelBytes(Long fileId, CustomsType customsType) throws IOException {
        CustomsAcceptanceExportContext ctx = getInvoiceExportContext(fileId);

        String templatePath = getTemplatePath(customsType, ctx.goodType());

        try (var templateStream = getClass().getResourceAsStream(templatePath)) {
            if (templateStream == null) {
                throw new IllegalStateException("未找到模板：" + templatePath);
            }
            try (Workbook workbook = ExcelUtils.readWorkbook(templateStream)) {
                if (customsType == CustomsType.IMPORT) {
                    customsAcceptanceExcelFiller.fillImportInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsAcceptanceExcelFiller.fillImportPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsAcceptanceExcelFiller.fillImportContractSheet(ctx, workbook.getSheet("合同"));
                } else if (ctx.goodType() == GoodType.BULK) {
                    customsAcceptanceExcelFiller.fillBulkInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsAcceptanceExcelFiller.fillBulkPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsAcceptanceExcelFiller.fillBulkContractSheet(ctx, workbook.getSheet("合同"));
                } else {
                    customsAcceptanceExcelFiller.fillInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsAcceptanceExcelFiller.fillPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsAcceptanceExcelFiller.fillContractSheet(ctx, workbook.getSheet("合同"));
                }
                customsAcceptanceExcelFiller.fillDeclareSheet(ctx, workbook.getSheet("报关单"));
                customsAcceptanceExcelFiller.fillDeclarationElementSheet(ctx, workbook.getSheet("申报要素"), customsType, ctx.goodType());

                var baos = new ByteArrayOutputStream();
                workbook.write(baos);
                return baos.toByteArray();
            }
        }
    }

    @Transactional(readOnly = true)
    public CustomsAcceptanceExportContext getInvoiceExportContext(Long fileId) {
        CustomsAcceptanceFileDto dto = getFileForExport(fileId);
        var file = customsAcceptanceFileRepository.require(fileId);
        var acceptance = Objects.requireNonNull(file.getCustomsAcceptance());
        Long acceptanceId = acceptance.getId();

        var requests = shipmentOrderRepository.findByCustomsAcceptanceId(acceptanceId);
        var requestAgg = customsAcceptanceExportAggregator.aggregateRequestHeader(requests);

        var materialGroups = customsAcceptanceDocumentBuilder.buildMaterialGroups(acceptanceId);
        var bulkGroups = customsAcceptanceDocumentBuilder.buildBulkGroups(acceptanceId);

        GroupBuildResult groupResult = GoodType.MATERIAL.equals(file.getGoodType())
            ? buildFromMaterialGroup(acceptanceId, file, materialGroups)
            : buildFromBulkGroup(acceptanceId, file, bulkGroups);

        String invoiceDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        var seller = acceptance.getSeller();
        var buyer = acceptance.getBuyer();

        var cusDeclareHead = file.getCusDeclareHead();
        var cusDeclareGoods = cusDeclareHead != null ? cusDeclareHead.getCusDeclareGoods() : null;

        return new CustomsAcceptanceExportContext(
            groupResult.supplierName(), invoiceDate, groupResult.supplierTaxNo(), groupResult.incoterms(), groupResult.supplierAddress(), groupResult.paymentMethod(),
            dto.getInvoiceNo(), acceptance.getCurrency(),
            requestAgg.shipFrom(), requestAgg.destination(), requestAgg.transportMode(),
            seller != null ? seller.getNameEn() : null,
            seller != null ? seller.getAddressEn() : null,
            seller != null ? seller.getName() : null,
            buyer != null ? buyer.getNameEn() : null,
            buyer != null ? buyer.getName() : null,
            buyer != null ? buyer.getAddressEn() : null,
            groupResult.lineRows(),
            groupResult.packingRows(),
            groupResult.packingTotalNetWeight(),
            groupResult.packingTotalGrossWeight(),
            groupResult.packingTotalVolume(),
            groupResult.packingTotalCartonQty(),
            cusDeclareGoods != null ? cusDeclareGoods : List.of(),
            file.getGoodType()
        );
    }

    private String getTemplatePath(CustomsType customsType, GoodType goodType) {
        if (customsType == CustomsType.IMPORT) {
            return "/templates/customs/LogisticsAcceptanceMaterialImport.xlsx";
        } else {
            if (goodType == GoodType.BULK) {
                return "/templates/customs/LogisticsAcceptanceBulkExport.xlsx";
            }
            return "/templates/customs/LogisticsAcceptanceMaterialExport.xlsx";
        }
    }

    private GroupBuildResult buildFromMaterialGroup(Long acceptanceId, CustomsAcceptanceFile file, Map<String, List<MaterialShipment>> materialGroups) {
        String key = acceptanceId + ":MATERIAL:"
                     + Optional.ofNullable(file.getGroupInvoiceNo()).orElse("")
                     + ":"
                     + Optional.ofNullable(file.getGroupSplitLabel()).orElse("");
        var group = materialGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<MaterialExportAgg> aggs = customsAcceptanceExportAggregator.buildMaterialExportAggs(group);
        var headerSrc = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var supplier = headerSrc.getSupplier();
        String supplierName = supplier != null ? supplier.getName() : null;
        String supplierTaxNo = supplier != null ? supplier.getTaxNumber() : null;
        String supplierAddress = supplier != null ? supplier.getAddress() : null;
        String incoterms = headerSrc.getShipmentOrderId() != null
            ? shipmentOrderRepository.findById(headerSrc.getShipmentOrderId())
            .map(r -> r.getIncoterms())
            .orElse(null)
            : null;

        List<String[]> lineRows = new ArrayList<>();
        List<String[]> packingRows = new ArrayList<>();
        BigDecimal packingNetTotal = BigDecimal.ZERO;
        BigDecimal packingGrossTotal = BigDecimal.ZERO;
        BigDecimal packingVolumeTotal = BigDecimal.ZERO;

        for (int i = 0; i < aggs.size(); i++) {
            var a = aggs.get(i);
            var s = a.first();
            var mat = s.getMaterial();
            var item = s.getMaterialBatch();
            String itemNoStr = Objects.nonNull(s.getItemNo()) ? String.valueOf(s.getItemNo()) : String.valueOf(i + 1);
            String desc = mat != null ? (StringUtils.isNotBlank(mat.getInvoiceName()) ? mat.getInvoiceName() : mat.getCode()) : "";
            String spec = mat != null ? mat.getSpecification() : null;
            String comp = mat != null ? mat.getComposition() : null;
            String hs = s.getMaterial().getHsCode();
            String country = supplier != null ? supplier.getCountry() : null;
            String qty = a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.shipQty(), 2) : null;
            String unitCode = mat != null ? mat.getBaseUnit() : null;
            String unit = customsAcceptanceExcelFiller.getUnitLabel(unitCode);
            String unitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(a.shipQty(), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (item != null && item.getContractUnitPrice() != null) {
                unitPrice = customsAcceptanceExcelFiller.formatDecimal(item.getContractUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            String customsName = mat != null ? mat.getInvoiceName() : null;
            String domesticSource = supplier != null ? supplier.getAddress() : null;
            lineRows.add(new String[]{
                itemNoStr, desc, spec, comp, hs, country, qty, unit, unitPrice, total, customsName, unit, domesticSource
            });

            String width = spec;
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalVol(), 3) : null;
            packingRows.add(new String[]{desc, width, comp, qty, unit, netW, grossW, vol, null});
            packingNetTotal = packingNetTotal.add(a.totalNet());
            packingGrossTotal = packingGrossTotal.add(a.totalGross());
            packingVolumeTotal = packingVolumeTotal.add(a.totalVol());
        }

        return new GroupBuildResult(
            supplierName,
            supplierTaxNo,
            incoterms,
            supplierAddress,
            null,
            lineRows,
            packingRows,
            customsAcceptanceExcelFiller.formatDecimal(packingNetTotal, 2),
            customsAcceptanceExcelFiller.formatDecimal(packingGrossTotal, 2),
            customsAcceptanceExcelFiller.formatDecimal(packingVolumeTotal, 3),
            ""
        );
    }

    private GroupBuildResult buildFromBulkGroup(Long acceptanceId, CustomsAcceptanceFile file, Map<String, List<BulkShipment>> bulkGroups) {
        String key = acceptanceId + ":BULK:" + (file.getGroupEmlHeadId() != null ? file.getGroupEmlHeadId() : "");
        var group = bulkGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<BulkExportAgg> bulkAggs = customsAcceptanceExportAggregator.buildBulkExportAggs(group);
        var headerBulk = bulkAggs.isEmpty() ? group.get(0) : bulkAggs.get(0).first();
        var factory = headerBulk.getOutboundFactory();
        String supplierName = factory != null ? factory.getName() : null;
        String supplierTaxNo = factory != null ? factory.getTaxNumber() : null;
        String supplierAddress = factory != null ? factory.getAddress() : null;
        String incoterms = headerBulk.getIncoterms();
        String paymentMethod = headerBulk.getPaymentMethod();

        List<String[]> lineRows = new ArrayList<>();
        List<String[]> packingRows = new ArrayList<>();
        BigDecimal packingNetTotal = BigDecimal.ZERO;
        BigDecimal packingGrossTotal = BigDecimal.ZERO;
        BigDecimal packingVolumeTotal = BigDecimal.ZERO;
        BigDecimal packingCartonTotal = BigDecimal.ZERO;

        for (int i = 0; i < bulkAggs.size(); i++) {
            var a = bulkAggs.get(i);
            var s = a.first();
            var style = s.getStyle();
            var order = s.getBulkOrder();
            String itemNoStr = Objects.nonNull(s.getItemNo()) ? String.valueOf(s.getItemNo()) : String.valueOf(i + 1);
            String desc = style != null ? (StringUtils.isNotBlank(style.getStyleDescription()) ? style.getStyleDescription() : style.getStyleName()) : "";
            String unitCode = style != null ? style.getGarmentUnit() : null;
            String unit = customsAcceptanceExcelFiller.getUnitLabel(unitCode);
            String qty = a.shipQty() > 0 ? String.valueOf(a.shipQty()) : null;
            String unitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (order != null && order.getUnitPrice() != null) {
                unitPrice = customsAcceptanceExcelFiller.formatDecimal(order.getUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            lineRows.add(new String[]{
                itemNoStr, desc, "", "", "", factory != null ? factory.getCountry() : null, qty, unit, unitPrice, total, desc, unit, factory != null ? factory.getAddress() : null
            });

            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? customsAcceptanceExcelFiller.formatDecimal(a.totalVol(), 3) : null;
            String cartons = a.cartonQty() > 0 ? String.valueOf(a.cartonQty()) : null;
            packingRows.add(new String[]{desc, null, null, qty, unit, netW, grossW, vol, cartons});
            packingNetTotal = packingNetTotal.add(a.totalNet());
            packingGrossTotal = packingGrossTotal.add(a.totalGross());
            packingVolumeTotal = packingVolumeTotal.add(a.totalVol());
            if (a.cartonQty() > 0) packingCartonTotal = packingCartonTotal.add(BigDecimal.valueOf(a.cartonQty()));
        }

        return new GroupBuildResult(
            supplierName,
            supplierTaxNo,
            incoterms,
            supplierAddress,
            paymentMethod,
            lineRows,
            packingRows,
            customsAcceptanceExcelFiller.formatDecimal(packingNetTotal, 2),
            customsAcceptanceExcelFiller.formatDecimal(packingGrossTotal, 2),
            customsAcceptanceExcelFiller.formatDecimal(packingVolumeTotal, 3),
            customsAcceptanceExcelFiller.formatDecimal(packingCartonTotal, 0)
        );
    }

    private void validateCostCompletion(Long acceptanceId) {
        var bulkShipments = bulkShipmentRepository.findByCustomsAcceptanceId(acceptanceId);
        for (var shipment : bulkShipments) {
            var bulkCost = shipment.getBulkCost();
            AssertionUtils.mustNotNull(bulkCost, "出货单未关联成本单，无法提交关务受理");
            AssertionUtils.must(bulkCost.getStatus() == BulkCostStatus.EFFECTIVE, "成本单未生效，无法提交关务受理");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCustomsInfo(UpdateCustomsInfoCommand command) {
        if (command.getBulkShipments() != null && !command.getBulkShipments().isEmpty()) {
            for (var info : command.getBulkShipments()) {
                var shipment = bulkShipmentRepository.findById(info.getId()).orElse(null);
                if (shipment == null) continue;
                shipment.setItemNo(info.getItemNo());
                if (info.getEmlHeadId() != null) {
                    shipment.setEmlHead(sasNptsEmlHeadRepository.findById(info.getEmlHeadId()).orElse(null));
                } else {
                    shipment.setEmlHead(null);
                }
                shipment.setEmlItemNo(info.getEmlItemNo());
                bulkShipmentRepository.save(shipment);
            }
        }

        if (command.getMaterialShipments() != null && !command.getMaterialShipments().isEmpty()) {
            for (var info : command.getMaterialShipments()) {
                var shipment = materialShipmentRepository.findById(info.getId()).orElse(null);
                if (shipment == null) continue;
                shipment.setItemNo(info.getItemNo());
                if (info.getEmlHeadId() != null) {
                    shipment.setEmlHead(sasNptsEmlHeadRepository.findById(info.getEmlHeadId()).orElse(null));
                } else {
                    shipment.setEmlHead(null);
                }
                shipment.setEmlItemNo(info.getEmlItemNo());
                shipment.setSplitLabel(info.getSplitLabel());
                shipment.setBrand(info.getBrand());
                shipment.setInlandOrigin(info.getInlandOrigin());
                materialShipmentRepository.save(shipment);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<MaterialDto> listMaterials(Long acceptanceId) {
        var materialShipments = materialShipmentRepository.findByCustomsAcceptanceId(acceptanceId);
        var materialIds = materialShipments.stream()
            .map(s -> s.getMaterial() != null ? s.getMaterial().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        return materialRepository.findAllById(materialIds).stream()
            .map(materialConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialCustomsInfo(Long acceptanceId, List<UpdateMaterialCustomsCommand> commands) {
        customsAcceptanceRepository.require(acceptanceId);
        var now = java.time.LocalDateTime.now();
        for (var cmd : commands) {
            if (cmd.getMaterialId() == null) continue;
            var material = materialRepository.require(cmd.getMaterialId());
            material.setHsCode(cmd.getHsCode());
            material.setGdsModelDesc(cmd.getGdsModelDesc());
            material.setCustomsUnit(cmd.getCustomsUnit());
            material.setCustomsAt(now);
            materialRepository.save(material);
        }
    }

}
