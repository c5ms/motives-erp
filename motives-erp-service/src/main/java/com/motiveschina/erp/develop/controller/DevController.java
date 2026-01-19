package com.motiveschina.erp.develop.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.service.ProductionReportService;
import com.motiveschina.erp.application.service.ProductionScheduleService;
import com.motiveschina.erp.domain.common.material.*;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.plan.ProductionPlanRepository;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@Tag(name = "开发测试接口", description = "开发测试用的临时接口")
@RequiredArgsConstructor
public class DevController {

    private final MaterialRepository materialRepository;
    private final MaterialTypeRepository materialTypeRepository;
    private final MaterialPriceRepository materialPriceRepository;
    private final SupplierRepository supplierRepository;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportService productionReportService;
    private final ProductionScheduleService productionScheduleService;
    private final BulkOrderRepository bulkOrderRepository;
    private final FactoryRepository factoryRepository;

    @Operation(summary = "导入物料JSON文件")
    @PostMapping("dev.importMaterials")
    public void importMaterials() throws IOException {
        var jsonContent = Files.readString(Path.of("C:\\Users\\ross\\Desktop\\view_物料基础信息汇总.json"));
        var rootNode = objectMapper.readTree(jsonContent);
        var items = StreamSupport.stream(rootNode.spliterator(), false).toList();

        var supplierNames = new HashSet<String>();
        var materialTypeKeys = new HashSet<String>();

        for (var item : items) {
            var supplierName = getText(item, "常采供应商");
            if (StringUtils.isNotBlank(supplierName)) {
                supplierNames.add(supplierName);
            }

            var categoryText = getText(item, "物料类型");
            var category = "面料".equals(categoryText) ? MaterialCategory.FABRIC : MaterialCategory.ACCESSORY;
            var largeCategory = getText(item, "物料大类");
            var smallCategory = getText(item, "物料小类");

            if (StringUtils.isNotBlank(smallCategory) && StringUtils.isNotBlank(largeCategory)) {
                materialTypeKeys.add(category.getCode() + "|" + largeCategory + "|" + smallCategory);
                materialTypeKeys.add(category.getCode() + "|" + largeCategory);
            } else if (StringUtils.isNotBlank(largeCategory)) {
                materialTypeKeys.add(category.getCode() + "|" + largeCategory);
            }
        }

        var allSuppliers = supplierRepository.findAll().stream()
            .collect(Collectors.toMap(Supplier::getName, s -> s, (s1, s2) -> s1));

        var missingSupplierNames = supplierNames.stream()
            .filter(name -> !allSuppliers.containsKey(name))
            .collect(Collectors.toList());

        var suppliersToCreate = missingSupplierNames.stream()
            .map(name -> {
                var supplier = new Supplier();
                supplier.setName(name);
                supplier.setShortName(name.length() > 100 ? name.substring(0, 100) : name);
                supplier.setStatus(PartnerStatus.DRAFT);
                return supplier;
            })
            .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(suppliersToCreate)) {
            supplierRepository.saveAll(suppliersToCreate);
            suppliersToCreate.forEach(s -> allSuppliers.put(s.getName(), s));
        }

        var allMaterialTypes = materialTypeRepository.findAll();
        var materialTypeMap = new HashMap<String, MaterialType>();
        for (var mt : allMaterialTypes) {
            var key = mt.getCategory().getCode() + "|" + (mt.getParentId() != null ? "" : "") + mt.getName();
            if (mt.getParentId() != null) {
                var parent = allMaterialTypes.stream()
                    .filter(p -> Objects.equals(p.getId(), mt.getParentId()))
                    .findFirst()
                    .orElse(null);
                if (parent != null) {
                    key = mt.getCategory().getCode() + "|" + parent.getName() + "|" + mt.getName();
                }
            }
            materialTypeMap.put(key, mt);
        }

        var parentsToCreate = new LinkedHashMap<String, MaterialType>();
        var childrenToCreate = new LinkedHashMap<String, MaterialType>();

        for (var key : materialTypeKeys) {
            if (!materialTypeMap.containsKey(key)) {
                var parts = key.split("\\|");
                var category = MaterialCategory.FABRIC.getCode() == Integer.parseInt(parts[0])
                    ? MaterialCategory.FABRIC : MaterialCategory.ACCESSORY;

                if (parts.length == 3) {
                    var parentKey = parts[0] + "|" + parts[1];
                    if (!materialTypeMap.containsKey(parentKey) && !parentsToCreate.containsKey(parentKey)) {
                        var parent = new MaterialType();
                        parent.setCategory(category);
                        parent.setName(parts[1]);
                        parent.setParentId(null);
                        parentsToCreate.put(parentKey, parent);
                    }

                    var child = new MaterialType();
                    child.setCategory(category);
                    child.setName(parts[2]);
                    childrenToCreate.put(key, child);
                } else {
                    var materialType = new MaterialType();
                    materialType.setCategory(category);
                    materialType.setName(parts[1]);
                    materialType.setParentId(null);
                    parentsToCreate.put(key, materialType);
                }
            }
        }

        if (!parentsToCreate.isEmpty()) {
            var savedParents = materialTypeRepository.saveAll(parentsToCreate.values());
            for (var savedParent : savedParents) {
                savedParent.setCode(savedParent.getCategory().getCode() + "-" + savedParent.getId());
                savedParent.setPath(savedParent.getCategory().getLabel() + "/" + savedParent.getName());
                var parentKey = savedParent.getCategory().getCode() + "|" + savedParent.getName();
                materialTypeMap.put(parentKey, savedParent);
            }
            materialTypeRepository.saveAll(savedParents);
        }

        if (!childrenToCreate.isEmpty()) {
            for (var entry : childrenToCreate.entrySet()) {
                var key = entry.getKey();
                var child = entry.getValue();
                var parts = key.split("\\|");
                var parentKey = parts[0] + "|" + parts[1];
                var parent = materialTypeMap.get(parentKey);
                if (parent != null) {
                    child.setParentId(parent.getId());
                }
            }
            var savedChildren = materialTypeRepository.saveAll(childrenToCreate.values());
            for (var savedChild : savedChildren) {
                if (savedChild.getParentId() != null) {
                    var parent = materialTypeMap.values().stream()
                        .filter(p -> Objects.equals(p.getId(), savedChild.getParentId()))
                        .findFirst()
                        .orElse(null);
                    if (parent != null) {
                        savedChild.setCode(parent.getCode() + "-" + savedChild.getId());
                        savedChild.setPath(parent.getPath() + "/" + savedChild.getName());
                    }
                } else {
                    savedChild.setCode(savedChild.getCategory().getCode() + "-" + savedChild.getId());
                    savedChild.setPath(savedChild.getCategory().getLabel() + "/" + savedChild.getName());
                }
                var childKey = buildMaterialTypeKey(savedChild, materialTypeMap);
                materialTypeMap.put(childKey, savedChild);
            }
            materialTypeRepository.saveAll(savedChildren);
        }

        var materialsToSave = new ArrayList<Material>();
        var materialPriceMap = new LinkedHashMap<Material, BigDecimal>();
        var transactionSize = 1000;
        var batchSize = 100;

        for (var item : items) {
            var materialData = convertToMaterial(item, allSuppliers, materialTypeMap);
            if (materialData == null) {
                continue;
            }

            var material = materialData.material;
            materialsToSave.add(material);
            if (materialData.price != null) {
                materialPriceMap.put(material, materialData.price);
            }

            if (materialsToSave.size() >= transactionSize) {
                saveBatch(materialsToSave, materialPriceMap, batchSize);
                materialsToSave.clear();
                materialPriceMap.clear();
            }
        }

        if (CollectionUtils.isNotEmpty(materialsToSave)) {
            saveBatch(materialsToSave, materialPriceMap, batchSize);
        }
    }

    private void saveBatch(List<Material> materialsToSave, Map<Material, BigDecimal> materialPriceMap, int batchSize) {
        var currentBatch = new ArrayList<>(materialsToSave);
        var currentPriceMap = new LinkedHashMap<>(materialPriceMap);

        transactionTemplate.executeWithoutResult(status -> {
            for (var i = 0; i < currentBatch.size(); i += batchSize) {
                var endIndex = Math.min(i + batchSize, currentBatch.size());
                var batch = new ArrayList<>(currentBatch.subList(i, endIndex));
                var savedMaterials = materialRepository.saveAll(batch);
                var pricesToSave = new ArrayList<MaterialPrice>();
                for (var j = 0; j < savedMaterials.size(); j++) {
                    var savedMaterial = savedMaterials.get(j);
                    var originalMaterial = batch.get(j);
                    var priceValue = currentPriceMap.get(originalMaterial);
                    if (priceValue != null) {
                        var price = new MaterialPrice();
                        price.setMaterial(savedMaterial);
                        price.setPrice(priceValue);
                        price.setStatus(MaterialPriceStatus.ENABLED);
                        price.setRegisterDate(LocalDate.now());
                        pricesToSave.add(price);
                    }
                }
                if (CollectionUtils.isNotEmpty(pricesToSave)) {
                    materialPriceRepository.saveAll(pricesToSave);
                }
            }
        });
    }

    private MaterialData convertToMaterial(JsonNode item, Map<String, Supplier> suppliers,
                                           Map<String, MaterialType> materialTypeMap) {
        var categoryText = getText(item, "物料类型");
        var category = "面料".equals(categoryText) ? MaterialCategory.FABRIC : MaterialCategory.ACCESSORY;

        var largeCategory = getText(item, "物料大类");
        var smallCategory = getText(item, "物料小类");

        String typeKey;
        if (StringUtils.isNotBlank(smallCategory) && StringUtils.isNotBlank(largeCategory)) {
            typeKey = category.getCode() + "|" + largeCategory + "|" + smallCategory;
        } else if (StringUtils.isNotBlank(largeCategory)) {
            typeKey = category.getCode() + "|" + largeCategory;
        } else {
            return null;
        }

        var materialType = materialTypeMap.get(typeKey);
        if (materialType == null) {
            return null;
        }

        var supplierName = getText(item, "常采供应商");
        var supplier = StringUtils.isNotBlank(supplierName) ? suppliers.get(supplierName) : null;
        if (supplier == null) {
            return null;
        }

        var supplierMaterialNo = getText(item, "物料品号");
        var purchaseCurrency = getText(item, "采购币种");
        var specialPrice = false;

        var material = new Material();

        material.setCategory(category);
        material.setType(materialType.getCode());
        material.setPath(materialType.getPath());
        material.setNature(materialType.getNature());
        material.setSupplier(supplier);
        material.setSupplierMaterialNo(supplierMaterialNo);
        material.setInternalMaterialNo(getText(item, "景泰蓝品号"));
        material.setPurchaseUnit(getText(item, "采购单位"));
        material.setPurchaseCurrency(purchaseCurrency);
        material.setBaseUnit(getText(item, "单位"));
        material.setInvoiceName(getText(item, "开票品名"));
        material.setCustomsName(getText(item, "报关品名描述"));
        material.setSpecification(getText(item, "规格"));
        material.setComposition(getText(item, "成份"));
        material.setWidth(parseWidth(getText(item, "规格")));
        material.setWeight(parseWeight(getText(item, "克重")));
        material.setConversionRate(parseDecimal(getText(item, "采购转换比率"), BigDecimal.ONE));
        material.setRemark(getText(item, "采购备注"));
        material.setColor(getText(item, "颜色"));
        material.setSource(Strings.CS.equals(getText(item, "原始类别"),"自主采购")?MaterialSource.SELF:MaterialSource.CUSTOMER);
        material.setSpecialPrice(specialPrice);
        material.setStatus("否".equals(getText(item, "是否停用")) ? MaterialStatus.DISABLED : MaterialStatus.ENABLED);

        material.setSchemaVersion(Material.SCHEMA_V_1_0);
        material.tidy();

        var purchasePriceText = getText(item, "采购价");
        BigDecimal price = null;
        if (StringUtils.isNotBlank(purchasePriceText)) {
            price = parseDecimal(purchasePriceText, null);
            material.setPurchasePrice(price);
        }

        return new MaterialData(material, price);
    }

    private String buildMaterialTypeKey(MaterialType mt, Map<String, MaterialType> materialTypeMap) {
        if (mt.getParentId() != null) {
            var parent = materialTypeMap.values().stream()
                .filter(t -> Objects.equals(t.getId(), mt.getParentId()))
                .findFirst()
                .orElse(null);
            if (parent != null) {
                return mt.getCategory().getCode() + "|" + parent.getName() + "|" + mt.getName();
            }
        }
        return mt.getCategory().getCode() + "|" + mt.getName();
    }

    private static class MaterialData {
        final Material material;
        final BigDecimal price;

        MaterialData(Material material, BigDecimal price) {
            this.material = material;
            this.price = price;
        }
    }

    private String getText(JsonNode node, String key) {
        var value = node.get(key);
        return value != null && !value.isNull() ? value.asText() : null;
    }

    private BigDecimal parseDecimal(String text, BigDecimal defaultValue) {
        if (StringUtils.isBlank(text)) {
            return defaultValue;
        }
        try {
            return new BigDecimal(text.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private BigDecimal parseWeight(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        var weightText = text.toUpperCase().replace("G/M2", "").replace("G/M²", "").trim();
        return parseDecimal(weightText, null);
    }

    private String parseWidth(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        if (text.toUpperCase().contains("CM")) {
            return text;
        }
        return null;
    }


    @Operation(summary = "随机填日报", description = "开发测试用，为指定生产计划随机生成日报数据")
    @PostMapping("dev.randomFillProductionReports")
    public void randomFillProductionReports(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanRepository.require(planId);
        var schedules = productionScheduleRepository.findByPlanId(planId);
        if (schedules.isEmpty()) {
            return;
        }
        var bulkOrder = bulkOrderRepository.findById(plan.getBulkOrderId()).orElse(null);
        if (bulkOrder == null) {
            return;
        }
        var bulkOrderItemMap = bulkOrder.getItems().stream()
            .collect(Collectors.toMap(BulkOrderItem::getId, item -> item));

        var random = new Random();
        var today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            var reportDate = today.minusDays(i);
            var schedule = schedules.get(random.nextInt(schedules.size()));
            var factory = schedule.getFactory();

            var planItem = plan.getItems().stream()
                .filter(item -> {
                    var pendingQty = item.getQuantity().getDemand() - item.getQuantity().getProduced();
                    return pendingQty > 0;
                })
                .findFirst()
                .orElse(null);
            if (planItem == null) {
                continue;
            }

            var bulkOrderItem = bulkOrderItemMap.get(planItem.getBulkOrderItemId());
            if (bulkOrderItem == null) {
                continue;
            }

            var pendingQty = planItem.getQuantity().getDemand() - planItem.getQuantity().getProduced();
            var offlineQuantity = pendingQty > 0 ? random.nextInt(Math.min(pendingQty, 50)) + 1 : 0;
            var onlineQuantity = offlineQuantity > 0 ? offlineQuantity + random.nextInt(10) : 0;
            var cuttingQuantity = onlineQuantity > 0 ? onlineQuantity + random.nextInt(5) : 0;
            var ironingQuantity = offlineQuantity > 0 ? offlineQuantity - random.nextInt(Math.min(offlineQuantity, 3)) : 0;
            var packagingQuantity = ironingQuantity > 0 ? ironingQuantity - random.nextInt(Math.min(ironingQuantity, 2)) : 0;

            var reportDto = ProductionReportDto.builder()
                .planId(planId)
                .scheduleId(schedule.getId())
                .reportDate(reportDate)
                .factoryId(factory.getId())
                .color(bulkOrderItem.getColor())
                .cuttingQuantity(cuttingQuantity)
                .onlineQuantity(onlineQuantity)
                .offlineQuantity(offlineQuantity)
                .ironingQuantity(ironingQuantity)
                .packagingQuantity(packagingQuantity)
                .registeredCount(20 + random.nextInt(30))
                .attendanceCount(18 + random.nextInt(25))
                .remark("随机生成的测试数据")
                .build();
            productionReportService.save(reportDto);
        }
    }

    @Operation(summary = "随机排产", description = "开发测试用，为指定生产计划随机生成排产数据")
    @PostMapping("dev.randomFillProductionSchedules")
    public void randomFillProductionSchedules(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanRepository.require(planId);
        var existingFactories = productionScheduleRepository.findFactoryIdsByPlanId(planId);
        List<Factory> factories;
        if (existingFactories.isEmpty()) {
            var allFactories = factoryRepository.findAll();
            if (allFactories.isEmpty()) {
                return;
            }
            factories = allFactories;
        } else {
            factories = existingFactories;
        }

        var random = new Random();
        var currencies = List.of("CNY", "USD", "EUR");
        var today = LocalDate.now();
        var usedFactoryIndices = new HashSet<Integer>();
        var targetCount = Math.min(4, factories.size());
        var planItems = plan.getItems().stream()
            .filter(item -> item.getQuantity().getDemand() - item.getQuantity().getScheduled() > 0)
            .toList();

        if (planItems.isEmpty()) {
            return;
        }

        for (int i = 0; i < targetCount; i++) {
            var factoryIndex = random.nextInt(factories.size());
            if (factories.size() >= targetCount) {
                while (usedFactoryIndices.contains(factoryIndex)) {
                    factoryIndex = random.nextInt(factories.size());
                }
                usedFactoryIndices.add(factoryIndex);
            }
            var factory = factories.get(factoryIndex);
            var deliveryDate = today.plusDays(30 + random.nextInt(60));
            var currency = currencies.get(random.nextInt(currencies.size()));
            var unitPrice = BigDecimal.valueOf(10 + random.nextDouble() * 50).setScale(2, java.math.RoundingMode.HALF_UP);
            var firstWeekCapacity = 50 + random.nextInt(100);
            var secondWeekCapacity = 80 + random.nextInt(120);

            var scheduleItems = planItems.stream()
                .map(planItem -> {
                    var pendingQty = planItem.getQuantity().getDemand() - planItem.getQuantity().getScheduled();
                    if (pendingQty <= 0) {
                        return null;
                    }
                    var quantity = random.nextInt(Math.min(pendingQty, 100)) + 1;
                    return ProductionScheduleItemDto.builder()
                        .planItemId(planItem.getId())
                        .quantity(quantity)
                        .build();
                })
                .filter(Objects::nonNull)
                .filter(item -> item.getQuantity() > 0)
                .toList();

            if (scheduleItems.isEmpty()) {
                continue;
            }

            var scheduleDto = ProductionScheduleDto.builder()
                .planId(planId)
                .factoryId(factory.getId())
                .deliveryDate(deliveryDate)
                .currency(currency)
                .unitPrice(unitPrice)
                .firstWeekCapacity(firstWeekCapacity)
                .secondWeekCapacity(secondWeekCapacity)
                .materialReadyDate(today.plusDays(5 + random.nextInt(10)))
                .materialReleaseDate(today.plusDays(10 + random.nextInt(10)))
                .productionStartDate(today.plusDays(15 + random.nextInt(10)))
                .actualCuttingDate(today.plusDays(12 + random.nextInt(5)))
                .items(scheduleItems)
                .build();
            productionScheduleService.saveSchedule(planId, scheduleDto);
        }
    }

}
