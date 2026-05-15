package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.CustomsDeclarationConverter;
import com.motiveschina.erp.application.converter.CustomsDeclarationFileConverter;
import com.motiveschina.erp.application.converter.CusDeclareGoodConverter;
import com.motiveschina.erp.application.converter.DeclarationElementConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.MaterialShipmentConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.dto.CustomsDeclarationDto;
import com.motiveschina.erp.application.model.dto.CustomsDeclarationFileDto;
import com.motiveschina.erp.application.model.dto.CusDeclareGoodDto;
import com.motiveschina.erp.application.model.dto.DeclarationElementDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.command.DeclarationElementUpdateCommand;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.query.CustomsDeclarationQuery;
import com.motiveschina.erp.application.service.support.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.customs.*;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclaration;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationFile;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationFileRepository;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationRepository;
import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationStatus;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

@Service
@RequiredArgsConstructor
public class CustomsDeclarationService {

    private final CustomsDeclarationRepository customsDeclarationRepository;
    private final CustomsDeclarationFileRepository customsDeclarationFileRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final CusDeclareHeadRepository cusDeclareHeadRepository;
    private final CusDeclareGoodRepository cusDeclareGoodRepository;
    private final DeclarationElementRepository declarationElementRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final CustomsDeclarationConverter customsDeclarationConverter;
    private final CustomsDeclarationFileConverter customsDeclarationFileConverter;
    private final CusDeclareGoodConverter cusDeclareGoodConverter;
    private final DeclarationElementConverter declarationElementConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialShipmentConverter materialShipmentConverter;
    private final CustomsDeclarationDocumentBuilder customsDeclarationDocumentBuilder;
    private final CustomsDeclarationExportAggregator customsDeclarationExportAggregator;
    private final CustomsDeclarationExcelFiller customsDeclarationExcelFiller;

    @Transactional(rollbackFor = Exception.class)
    public CustomsDeclarationDto create(CustomsDeclarationDto dto) {
        var declaration = new CustomsDeclaration();
        declaration.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_DECLARATION));
        declaration.setCustomer(customerRepository.require(dto.getCustomerId()));
        declaration.setGoodType(dto.getGoodType() != null ? dto.getGoodType() : DeliveryGoodType.BULK);
        declaration.setTradeMode(dto.getTradeMode() != null ? dto.getTradeMode() : DeliveryTradeMode.EXPORT);
        declaration.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        declaration.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        declaration.setCurrency(dto.getCurrency());
        declaration.setPortOfLoading(dto.getPortOfLoading());
        declaration.setPortOfDestination(dto.getPortOfDestination());
        declaration.setRemark(dto.getRemark());
        return customsDeclarationConverter.toDto(customsDeclarationRepository.save(declaration));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsDeclarationDto save(CustomsDeclarationDto dto) {
        var declaration = Optional.ofNullable(dto.getId())
            .map(customsDeclarationRepository::require)
            .orElseGet(CustomsDeclaration::new);
        if (declaration.isNew()) {
            declaration.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_CUSTOMS_DECLARATION));
        } else {
            AssertionUtils.must(declaration.getStatus() == CustomsDeclarationStatus.DRAFT, "已生效的报关受理不允许修改");
        }
        declaration.setCustomer(customerRepository.require(dto.getCustomerId()));
        declaration.setBuyer(dto.getBuyerId() != null ? companyRepository.require(dto.getBuyerId()) : null);
        declaration.setSeller(dto.getSellerId() != null ? companyRepository.require(dto.getSellerId()) : null);
        declaration.setGoodType(dto.getGoodType());
        declaration.setTradeMode(dto.getTradeMode());
        declaration.setCurrency(dto.getCurrency());
        declaration.setPortOfLoading(dto.getPortOfLoading());
        declaration.setPortOfDestination(dto.getPortOfDestination());
        declaration.setRemark(dto.getRemark());
        return customsDeclarationConverter.toDto(customsDeclarationRepository.save(declaration));
    }

    @Transactional(readOnly = true)
    public CustomsDeclarationDto getById(Long id) {
        return customsDeclarationConverter.toDto(customsDeclarationRepository.require(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomsDeclarationDto> query(CustomsDeclarationQuery query, Pageable pageable) {
        var spec = Specifications.query(CustomsDeclaration.class)
            .and(query.getCustomerId() != null, (root, q, cb) -> cb.equal(root.get(CustomsDeclaration.Fields.customer), query.getCustomerId()))
            .and(query.getGoodType() != null, (root, q, cb) -> cb.equal(root.get(CustomsDeclaration.Fields.goodType), query.getGoodType()))
            .and(query.getTradeMode() != null, (root, q, cb) -> cb.equal(root.get(CustomsDeclaration.Fields.tradeMode), query.getTradeMode()))
            .and(query.getStatus() != null, (root, q, cb) -> cb.equal(root.get(CustomsDeclaration.Fields.status), query.getStatus()))
            .and(query.getPortOfLoading() != null, (root, q, cb) -> cb.like(root.get(CustomsDeclaration.Fields.portOfLoading), "%" + query.getPortOfLoading() + "%"))
            .and(query.getPortOfDestination() != null, (root, q, cb) -> cb.like(root.get(CustomsDeclaration.Fields.portOfDestination), "%" + query.getPortOfDestination() + "%"))
            .getSpec();
        return customsDeclarationRepository.findAll(spec, pageable)
            .map(customsDeclarationConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsDeclarationDto addDeliveryRequests(Long declarationId, List<Long> deliveryRequestIds) {
        var declaration = customsDeclarationRepository.require(declarationId);
        AssertionUtils.must(declaration.getStatus() == CustomsDeclarationStatus.DRAFT, "只有草稿状态可添加出运委托");
        AssertionUtils.mustNotNull(declaration.getPortOfLoading(), "报关受理起运港未填写");
        AssertionUtils.mustNotNull(declaration.getPortOfDestination() , "报关受理目的港未填写");

        if (deliveryRequestIds == null || deliveryRequestIds.isEmpty()) {
            return customsDeclarationConverter.toDto(declaration);
        }

        for (Long requestId : deliveryRequestIds) {
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null) continue;

            AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.EFFECTIVE, "委托未生效，不可添加到报关受理");
            AssertionUtils.must(request.getCustomsStatus() == CompleteStatus.PENDING, "委托报关状态已非待分配，不可重复添加");
            AssertionUtils.mustHasTheSameId(request.getBuyer(), declaration.getBuyer(), "委托买方与报关受理不一致");
            AssertionUtils.mustHasTheSameId(request.getSeller(), declaration.getSeller(), "委托卖方与报关受理不一致");
            AssertionUtils.mustHasTheSameId(request.getCustomer(), declaration.getCustomer(), "委托客户与报关受理客户不一致");
            AssertionUtils.must(request.getGoodType() == declaration.getGoodType(), "委托货物类型与报关受理不一致");
            AssertionUtils.must(request.getTradeMode() == declaration.getTradeMode(), "委托报关模式与报关受理不一致");

            List<BulkShipment> bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
            for (var ship : bulkShipments) {
                ship.setCustomsDeclarationId(declarationId);
            }
            bulkShipmentRepository.saveAll(bulkShipments);

            List<MaterialShipment> materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
            for (var ship : materialShipments) {
                ship.setCustomsDeclarationId(declarationId);
            }
            materialShipmentRepository.saveAll(materialShipments);

            request.assignToCustomsDeclaration(declarationId);
            deliveryRequestRepository.save(request);
        }

        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        declaration.updateFromRequests(requests);

        return customsDeclarationConverter.toDto(customsDeclarationRepository.save(declaration));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsDeclarationDto removeDeliveryRequest(Long declarationId, Long requestId) {
        var declaration = customsDeclarationRepository.require(declarationId);
        AssertionUtils.must(declaration.getStatus() == CustomsDeclarationStatus.DRAFT, "只有草稿可移除委托");

        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(
            Objects.equals(request.getCustomsDeclarationId(), declarationId),
            "委托不属于此报关受理"
        );

        List<BulkShipment> bulkShipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        for (var ship : bulkShipments) {
            ship.setCustomsDeclarationId(null);
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        List<MaterialShipment> materialShipments = materialShipmentRepository.findByDeliveryRequestId(requestId);
        for (var ship : materialShipments) {
            ship.setCustomsDeclarationId(null);
        }
        materialShipmentRepository.saveAll(materialShipments);

        request.unassignCustomsDeclaration();
        deliveryRequestRepository.save(request);

        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        declaration.updateFromRequests(requests);

        return customsDeclarationConverter.toDto(customsDeclarationRepository.save(declaration));
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listBoundDeliveryRequests(Long declarationId) {
        return deliveryRequestRepository.findByCustomsDeclarationId(declarationId).stream()
            .map(deliveryRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(Long declarationId) {
        var declaration = customsDeclarationRepository.findById(declarationId).orElse(null);
        if (declaration == null || declaration.getCustomer() == null
            || declaration.getGoodType() == null || declaration.getTradeMode() == null) {
            return List.of();
        }
        var requests = deliveryRequestRepository.findAvailableRequestsForCustomsDeclaration(
            declaration.getCustomer().getId(),
            List.of(DeliveryRequestStatus.EFFECTIVE),
            declaration.getGoodType(),
            declaration.getTradeMode()
        );
        return requests.stream()
            .map(deliveryRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long declarationId) {
        return bulkShipmentRepository.findByCustomsDeclarationId(declarationId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialShipmentDto> listMaterialShipments(Long declarationId) {
        return materialShipmentRepository.findByCustomsDeclarationId(declarationId).stream()
            .map(materialShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomsDeclarationDto submit(Long declarationId) {
        var declaration = customsDeclarationRepository.require(declarationId);
        declaration.submit();

        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        for (var request : requests) {
            request.completeCustoms();
        }
        deliveryRequestRepository.saveAll(requests);

        return customsDeclarationConverter.toDto(customsDeclarationRepository.save(declaration));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long declarationId) {
        var declaration = customsDeclarationRepository.require(declarationId);
        AssertionUtils.must(declaration.getStatus() == CustomsDeclarationStatus.DRAFT, "仅草稿可删除");

        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        for (var request : requests) {
            request.unassignCustomsDeclaration();
        }
        deliveryRequestRepository.saveAll(requests);

        customsDeclarationRepository.delete(declaration);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<CustomsDeclarationFileDto> generateDocuments(Long declarationId) {
        var declaration = customsDeclarationRepository.require(declarationId);
        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);

        var existingDocs = customsDeclarationFileRepository.findByCustomsDeclarationId(declarationId);
        if (!existingDocs.isEmpty()) {
            cusDeclareHeadRepository.deleteAll(existingDocs.stream().map(CustomsDeclarationFile::getCusDeclareHead).toList());
            customsDeclarationFileRepository.deleteAll(existingDocs);
        }

        List<CustomsDeclarationFile> saveList = new ArrayList<>();
        if (declaration.getGoodType() == DeliveryGoodType.MATERIAL) {
            var materialGroups = customsDeclarationDocumentBuilder.buildMaterialGroups(declarationId);
            for (var entry : materialGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsDeclarationDocumentBuilder.buildFileDtoFromMaterialGroup(group);
                if (dto == null) continue;
                var head = customsDeclarationDocumentBuilder.buildCusDeclareHeadFromMaterialGroup(declaration, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new CustomsDeclarationFile();
                entity.setCustomsDeclaration(declaration);
                declaration.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        } else if (declaration.getGoodType() == DeliveryGoodType.BULK) {
            var bulkGroups = customsDeclarationDocumentBuilder.buildBulkGroups(declarationId);
            for (var entry : bulkGroups.entrySet()) {
                var group = entry.getValue();
                var dto = customsDeclarationDocumentBuilder.buildFileDtoFromBulkGroup(group);
                if (dto == null) continue;
                var head = customsDeclarationDocumentBuilder.buildCusDeclareHeadFromBulkGroup(declaration, group, requests);
                head = cusDeclareHeadRepository.save(head);
                var entity = new CustomsDeclarationFile();
                entity.setCustomsDeclaration(declaration);
                declaration.getFiles().add(entity);
                entity.setGoodType(dto.getGoodType());
                entity.setGroupInvoiceNo(dto.getGroupInvoiceNo());
                entity.setGroupSplitLabel(dto.getGroupSplitLabel());
                entity.setGroupEmlHeadId(dto.getGroupEmlHeadId());
                entity.setInvoiceNo(dto.getInvoiceNo());
                entity.setCusDeclareHead(head);
                saveList.add(entity);
            }
        }
        customsDeclarationFileRepository.saveAll(saveList);
        return saveList.stream().map(customsDeclarationFileConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CustomsDeclarationFileDto> listDocuments(Long declarationId) {
        var files = customsDeclarationFileRepository.findByCustomsDeclarationId(declarationId);
        return files.stream().map(customsDeclarationFileConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CusDeclareGoodDto> listDeclarationGoods(Long fileId) {
        var file = customsDeclarationFileRepository.findById(fileId).orElse(null);
        if (file == null || file.getCusDeclareHead() == null) {
            return List.of();
        }
        var head = file.getCusDeclareHead();
        var goods = cusDeclareGoodRepository.findByCusDeclareHead(head);
        return goods.stream().map(cusDeclareGoodConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDeclarationElement(DeclarationElementUpdateCommand command) {
        var good = cusDeclareGoodRepository.findById(command.getCusDeclareGoodId()).orElse(null);
        if (good == null) return;

        good.setGdsHsCode(command.getHsCode());
        good.setGdsName(command.getDeclarationName());
        good.setDeclarationElement(command.getDeclarationElement());
        good.setStuff(command.getStuff());
        good.setGoodsSpec(command.getGoodsSpec());
        good.setGoodsModel(command.getGoodsModel());
        good.setGoodsBrand(command.getGoodsBrand());
        good.setDeclUnit(command.getUnit());
        good.setDestPlaceCode(command.getDomesticSource());
        cusDeclareGoodRepository.save(good);

        var existingTemplate = declarationElementRepository.findExactMatch(
            command.getType(),
            command.getStyleId(),
            command.getMaterialId(),
            command.getHsCode(),
            command.getDeclarationName(),
            command.getDeclarationElement(),
            command.getUnit(),
            command.getDomesticSource()
        );

        if (existingTemplate.isPresent()) {
            return;
        }

        var template = new DeclarationElement();
        template.setType(command.getType());
        if (command.getType() == DeclarationElementType.BULK && command.getStyleId() != null) {
            template.setStyle(styleRepository.require(command.getStyleId()));
        } else if (command.getType() == DeclarationElementType.MATERIAL && command.getMaterialId() != null) {
            template.setMaterial(materialRepository.require(command.getMaterialId()));
        }
        template.setHsCode(command.getHsCode());
        template.setDeclarationName(command.getDeclarationName());
        template.setDeclarationElement(command.getDeclarationElement());
        template.setUnit(command.getUnit());
        template.setDomesticSource(command.getDomesticSource());
        declarationElementRepository.save(template);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDeclarationElements(List<DeclarationElementUpdateCommand> commands) {
        for (var command : commands) {
            updateDeclarationElement(command);
        }
    }

    @Transactional(readOnly = true)
    public Optional<DeclarationElementDto> getLatestDeclarationElementTemplate(DeclarationElementType type, Long styleId, Long materialId) {
        if (type == DeclarationElementType.BULK && styleId != null) {
            return declarationElementRepository.findFirstByStyle_IdOrderByCreateAtDesc(styleId)
                .map(declarationElementConverter::toDto);
        } else if (type == DeclarationElementType.MATERIAL && materialId != null) {
            return declarationElementRepository.findFirstByMaterial_IdOrderByCreateAtDesc(materialId)
                .map(declarationElementConverter::toDto);
        }
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public DocumentExportResult exportDocument(Long fileId) throws IOException {
        var file = customsDeclarationFileRepository.require(fileId);
        var declaration = file.getCustomsDeclaration();
        AssertionUtils.must(declaration != null, "报关受理信息不存在");

        var tradeMode = declaration.getTradeMode();
        AssertionUtils.must(tradeMode != DeliveryTradeMode.NO_DECLARATION, "报关模式为不报关，无法导出单据");

        var dto = getFileForExport(fileId);
        String invNo = dto.getInvoiceNo() != null ? dto.getInvoiceNo().trim() : String.valueOf(fileId);
        byte[] bytes = buildInvoiceExcelBytes(fileId, tradeMode);
        return new DocumentExportResult("报关受理_" + invNo + ".xlsx", bytes);
    }

    @Transactional(readOnly = true)
    public CustomsDeclarationFileDto getFileForExport(Long fileId) {
        var file = customsDeclarationFileRepository.require(fileId);
        var declaration = file.getCustomsDeclaration();
        AssertionUtils.must(declaration != null, "报关受理信息不存在，无法导出发票");
        Long declarationId = Objects.requireNonNull(declaration).getId();
        var list = listDocuments(declarationId);
        CustomsDeclarationFileDto dto = list.stream().filter(d -> Objects.equals(d.getGoodType(), file.getGoodType())
                                                               && Objects.equals(d.getGroupInvoiceNo(), file.getGroupInvoiceNo())
                                                               && Objects.equals(d.getGroupSplitLabel(), file.getGroupSplitLabel())
                                                               && Objects.equals(d.getGroupEmlHeadId(), file.getGroupEmlHeadId()))
            .findFirst().orElse(null);
        AssertionUtils.must(dto != null, "未找到对应分组发票数据，请先生成发票或检查出运明细");
        return dto;
    }

    @Transactional(readOnly = true)
    public byte[] buildInvoiceExcelBytes(Long fileId, DeliveryTradeMode tradeMode) throws IOException {
        CustomsDeclarationExportContext ctx = getInvoiceExportContext(fileId);

        String templatePath = getTemplatePath(tradeMode, ctx.goodType());

        try (var templateStream = getClass().getResourceAsStream(templatePath)) {
            if (templateStream == null) {
                throw new IllegalStateException("未找到模板：" + templatePath);
            }
            try (Workbook workbook = ExcelUtils.readWorkbook(templateStream)) {
                if (tradeMode == DeliveryTradeMode.IMPORT) {
                    customsDeclarationExcelFiller.fillImportInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsDeclarationExcelFiller.fillImportPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsDeclarationExcelFiller.fillImportContractSheet(ctx, workbook.getSheet("合同"));
                } else if (ctx.goodType() == DeliveryGoodType.BULK) {
                    customsDeclarationExcelFiller.fillBulkInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsDeclarationExcelFiller.fillBulkPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsDeclarationExcelFiller.fillBulkContractSheet(ctx, workbook.getSheet("合同"));
                } else {
                    customsDeclarationExcelFiller.fillInvoiceSheet(ctx, workbook.getSheet("发票"));
                    customsDeclarationExcelFiller.fillPackingSheet(ctx, workbook.getSheet("箱单"));
                    customsDeclarationExcelFiller.fillContractSheet(ctx, workbook.getSheet("合同"));
                }
                customsDeclarationExcelFiller.fillDeclareSheet(ctx, workbook.getSheet("报关单"));
                customsDeclarationExcelFiller.fillDeclarationElementSheet(ctx, workbook.getSheet("申报要素"), tradeMode, ctx.goodType());

                var baos = new ByteArrayOutputStream();
                workbook.write(baos);
                return baos.toByteArray();
            }
        }
    }

    private String getTemplatePath(DeliveryTradeMode tradeMode, DeliveryGoodType goodType) {
        if (tradeMode == DeliveryTradeMode.IMPORT) {
            return "/templates/customs/DeliveryBookingMaterialImport.xlsx";
        } else {
            if (goodType == DeliveryGoodType.BULK) {
                return "/templates/customs/DeliveryBookingBulkExport.xlsx";
            }
            return "/templates/customs/DeliveryBookingMaterialExport.xlsx";
        }
    }

    @Transactional(readOnly = true)
    public CustomsDeclarationExportContext getInvoiceExportContext(Long fileId) {
        CustomsDeclarationFileDto dto = getFileForExport(fileId);
        var file = customsDeclarationFileRepository.require(fileId);
        var declaration = Objects.requireNonNull(file.getCustomsDeclaration());
        Long declarationId = declaration.getId();

        var requests = deliveryRequestRepository.findByCustomsDeclarationId(declarationId);
        var requestAgg = customsDeclarationExportAggregator.aggregateRequestHeader(requests);

        var materialGroups = customsDeclarationDocumentBuilder.buildMaterialGroups(declarationId);
        var bulkGroups = customsDeclarationDocumentBuilder.buildBulkGroups(declarationId);

        GroupBuildResult groupResult = DeliveryGoodType.MATERIAL.equals(file.getGoodType())
            ? buildFromMaterialGroup(declarationId, file, materialGroups)
            : buildFromBulkGroup(declarationId, file, bulkGroups);

        String invoiceDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        var seller = declaration.getSeller();
        var buyer = declaration.getBuyer();

        var cusDeclareHead = file.getCusDeclareHead();
        var cusDeclareGoods = cusDeclareHead != null ? cusDeclareHead.getCusDeclareGoods() : null;

        return new CustomsDeclarationExportContext(
            groupResult.supplierName(), invoiceDate, groupResult.supplierTaxNo(), groupResult.incoterms(), groupResult.supplierAddress(), groupResult.paymentMethod(),
            dto.getInvoiceNo(), declaration.getCurrency(),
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

    private GroupBuildResult buildFromMaterialGroup(Long declarationId, CustomsDeclarationFile file, Map<String, List<MaterialShipment>> materialGroups) {
        String key = declarationId + ":MATERIAL:"
                     + Optional.ofNullable(file.getGroupInvoiceNo()).orElse("")
                     + ":"
                     + Optional.ofNullable(file.getGroupSplitLabel()).orElse("");
        var group = materialGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<MaterialExportAgg> aggs = customsDeclarationExportAggregator.buildMaterialExportAggs(group);
        var headerSrc = aggs.isEmpty() ? group.get(0) : aggs.get(0).first();
        var supplier = headerSrc.getSupplier();
        String supplierName = supplier != null ? supplier.getName() : null;
        String supplierTaxNo = supplier != null ? supplier.getTaxNumber() : null;
        String supplierAddress = supplier != null ? supplier.getAddress() : null;
        String incoterms = headerSrc.getDeliveryRequestId() != null
            ? deliveryRequestRepository.findById(headerSrc.getDeliveryRequestId())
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
            String hs = s.getHsCode();
            String country = supplier != null ? supplier.getCountry() : null;
            String qty = a.shipQty().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.shipQty(), 2) : null;
            String unitCode = mat != null ? mat.getBaseUnit() : null;
            String unit = customsDeclarationExcelFiller.getUnitLabel(unitCode);
            String unitPrice = null;
            if (a.shipQty().compareTo(BigDecimal.ZERO) > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(a.shipQty(), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (item != null && item.getContractUnitPrice() != null) {
                unitPrice = customsDeclarationExcelFiller.formatDecimal(item.getContractUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            String customsName = mat != null ? mat.getInvoiceName() : null;
            String domesticSource = supplier != null ? supplier.getAddress() : null;
            lineRows.add(new String[]{
                itemNoStr, desc, spec, comp, hs, country, qty, unit, unitPrice, total, customsName, unit, domesticSource
            });

            String width = spec;
            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalVol(), 3) : null;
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
            customsDeclarationExcelFiller.formatDecimal(packingNetTotal, 2),
            customsDeclarationExcelFiller.formatDecimal(packingGrossTotal, 2),
            customsDeclarationExcelFiller.formatDecimal(packingVolumeTotal, 3),
            ""
        );
    }

    private GroupBuildResult buildFromBulkGroup(Long declarationId, CustomsDeclarationFile file, Map<String, List<BulkShipment>> bulkGroups) {
        String key = declarationId + ":BULK:" + (file.getGroupEmlHeadId() != null ? file.getGroupEmlHeadId() : "");
        var group = bulkGroups.get(key);
        if (group == null || group.isEmpty()) {
            return new GroupBuildResult(null, null, null, null, null, new ArrayList<>(), new ArrayList<>(), "", "", "", "");
        }

        List<BulkExportAgg> bulkAggs = customsDeclarationExportAggregator.buildBulkExportAggs(group);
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
            String unit = customsDeclarationExcelFiller.getUnitLabel(unitCode);
            String qty = a.shipQty() > 0 ? String.valueOf(a.shipQty()) : null;
            String unitPrice = null;
            if (a.shipQty() > 0 && a.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = a.totalAmount().divide(BigDecimal.valueOf(a.shipQty()), 2, RoundingMode.HALF_UP).toPlainString();
            } else if (order != null && order.getUnitPrice() != null) {
                unitPrice = customsDeclarationExcelFiller.formatDecimal(order.getUnitPrice(), 2);
            }
            String total = a.totalAmount().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalAmount(), 2) : null;
            lineRows.add(new String[]{
                itemNoStr, desc, "", "", "", factory != null ? factory.getCountry() : null, qty, unit, unitPrice, total, desc, unit, factory != null ? factory.getAddress() : null
            });

            String netW = a.totalNet().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalNet(), 2) : null;
            String grossW = a.totalGross().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalGross(), 2) : null;
            String vol = a.totalVol().compareTo(BigDecimal.ZERO) > 0 ? customsDeclarationExcelFiller.formatDecimal(a.totalVol(), 3) : null;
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
            customsDeclarationExcelFiller.formatDecimal(packingNetTotal, 2),
            customsDeclarationExcelFiller.formatDecimal(packingGrossTotal, 2),
            customsDeclarationExcelFiller.formatDecimal(packingVolumeTotal, 3),
            customsDeclarationExcelFiller.formatDecimal(packingCartonTotal, 0)
        );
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
                materialShipmentRepository.save(shipment);
            }
        }
    }
}
