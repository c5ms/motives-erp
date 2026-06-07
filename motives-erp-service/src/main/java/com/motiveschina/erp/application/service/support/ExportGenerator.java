package com.motiveschina.erp.application.service.support;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.motiveschina.erp.application.model.doc.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrder;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class ExportGenerator {

    private final MaterialExportRepository materialExportRepository;
    private final BulkShipmentRepository bulkShipmentRepository;

    public ExportInvoice generateExportInvoice(ExportOrder exportOrder) {
        // 规则：根据货物类型选择不同的生成逻辑
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            return generateMaterialExportInvoice(exportOrder);
        } else {
            return generateBulkExportInvoice(exportOrder);
        }
    }

    private ExportInvoice generateMaterialExportInvoice(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<MaterialExport> shipments = materialExportRepository.findByExportOrderId(exportOrder.getId()).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .sorted(Comparator.comparing(MaterialExport::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<MaterialExport> mergedShipments = mergeByItemNo(shipments);

        ExportInvoice invoice = new ExportInvoice();
        invoice.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        invoice.setInvoiceNo(getInvoiceNo(exportOrder));
        invoice.setInvoiceDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            invoice.setSellerName(exportOrder.getSeller().getNameEn());
            invoice.setSellerAddress(exportOrder.getSeller().getAddressEn());
            invoice.setBankerName(exportOrder.getSeller().getBankName());
            invoice.setBankerAddress(exportOrder.getSeller().getBankAddress());
        }

        invoice.setImporterName(getBuyerName(exportOrder));
        invoice.setImporterAddress(getBuyerAddress(exportOrder));
        invoice.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            invoice.setIncoterms(exportOrder.getIncoterms());
        }
        invoice.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);
        invoice.setCurrency("USD");
        invoice.setRemark(exportOrder.getRemark());

        invoice.setTotalAmount(calculateMaterialTotalAmount(shipments));
        invoice.setItems(generateMaterialInvoiceItems(mergedShipments));
        invoice.setBuyer(getBuyerName(exportOrder));
        invoice.setConsignmentPlace(exportOrder.getDepartureCountry());
        invoice.setFinalDestination(exportOrder.getDestinationCountry());
        invoice.setShipmentMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);

        return invoice;
    }

    private ExportInvoice generateBulkExportInvoice(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<BulkShipment> shipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(BulkShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        List<BulkShipment> mergedShipments = mergeBulkByItemNo(shipments);

        ExportInvoice invoice = new ExportInvoice();
        invoice.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        invoice.setInvoiceNo(getInvoiceNo(exportOrder));
        invoice.setInvoiceDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            invoice.setSellerName(exportOrder.getSeller().getNameEn());
            invoice.setSellerAddress(exportOrder.getSeller().getAddressEn());
            invoice.setBankerName(exportOrder.getSeller().getBankName());
            invoice.setBankerAddress(exportOrder.getSeller().getBankAddress());
        }

        invoice.setImporterName(getBuyerName(exportOrder));
        invoice.setImporterAddress(getBuyerAddress(exportOrder));
        invoice.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            invoice.setIncoterms(exportOrder.getIncoterms());
        }
        invoice.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);
        invoice.setCurrency("USD");
        invoice.setRemark(exportOrder.getRemark());

        invoice.setTotalAmount(calculateBulkTotalAmount(shipments));
        invoice.setItems(generateBulkInvoiceItems(mergedShipments));
        invoice.setConsigneeCustomer(bulkShipmentOrder != null ? bulkShipmentOrder.getCustomer() : null);
        invoice.setShipDate(bulkShipmentOrder != null ? bulkShipmentOrder.getShipmentDate() : null);
        invoice.setBuyer(getBuyerName(exportOrder));
        invoice.setConsignmentPlace(exportOrder.getDepartureCountry());
        invoice.setFinalDestination(exportOrder.getDestinationCountry());
        invoice.setShipmentMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);
        return invoice;
    }

    private List<ExportInvoiceItem> generateMaterialInvoiceItems(List<MaterialExport> shipments) {
        return shipments.stream().map(shipment -> {
            ExportInvoiceItem item = new ExportInvoiceItem();
            item.setMaterialExportId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String descriptionEn = null;
            String hsCode = null;
            String goodsNameCn = null;
            String unitCn = null;
            String unitEn = null;
            String compositionEn = null;
            String width = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                descriptionEn = material.getInvoiceNameEn();
                hsCode = material.getHsCode();
                goodsNameCn = material.getInvoiceName();
                unitCn = material.getCustomsUnit();
                unitEn = material.getBaseUnit();
                compositionEn = material.getCompositionEn();
                width = material.getSpecification();
            }

            if (shipment.getStyle() != null && descriptionEn == null) {
                descriptionEn = shipment.getStyle().getStyleName();
            }

            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }

            item.setDescriptionEn(descriptionEn);
            item.setHsCode(hsCode);
            item.setGoodsNameCn(goodsNameCn);
            item.setUnitCn(unitCn);
            item.setUnitEn(unitEn);
            item.setDomesticSource(shipment.getInlandOrigin());
            item.setComposition(compositionEn);
            item.setWidth(width);
            item.setOriginCountry("CHINA");

            item.setQuantity(shipment.getExportQuantity());
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());

            return item;
        }).toList();
    }

    private List<ExportInvoiceItem> generateBulkInvoiceItems(List<BulkShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportInvoiceItem item = new ExportInvoiceItem();
            item.setBulkShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String descriptionEn = null;
            String unitEn = null;

            String hsCode = null;

            // 规则：优先使用款式名称作为描述
            if (shipment.getStyle() != null) {
                descriptionEn = shipment.getStyle().getStyleName();
                unitEn = shipment.getStyle().getGarmentUnit();
            }

            // 规则：优先使用出货单上的 HS 编码
            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }

            item.setDescriptionEn(descriptionEn);
            item.setHsCode(hsCode);
            item.setDomesticSource(shipment.getInlandOrigin());
            item.setOriginCountry("CHINA");

            item.setQuantity(BigDecimal.valueOf(shipment.getShipQuantity()));
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());
            item.setUnitEn(unitEn);

            BulkOrder bulkOrder = shipment.getBulkOrder();
            if (bulkOrder != null) {
                item.setPo(bulkOrder.getPo());
                item.setPoItem(bulkOrder.getPoItem());
            }

            return item;
        }).toList();
    }

    public ExportPackingList generateExportPackingList(ExportOrder exportOrder) {
        // 规则：根据货物类型选择不同的生成逻辑
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            return generateMaterialExportPackingList(exportOrder);
        } else {
            return generateBulkExportPackingList(exportOrder);
        }
    }

    private ExportPackingList generateMaterialExportPackingList(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<MaterialExport> shipments = materialExportRepository.findByExportOrderId(exportOrder.getId()).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .sorted(Comparator.comparing(MaterialExport::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<MaterialExport> mergedShipments = mergeByItemNo(shipments);

        ExportPackingList packingList = new ExportPackingList();
        packingList.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        packingList.setPackingListNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());
        packingList.setInvoiceCurrency("USD");

        if (exportOrder.getSeller() != null) {
            packingList.setSellerName(exportOrder.getSeller().getNameEn());
            packingList.setSellerAddress(exportOrder.getSeller().getAddressEn());
        }

        packingList.setImporterName(getBuyerName(exportOrder));
        packingList.setImporterAddress(getBuyerAddress(exportOrder));
        packingList.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            packingList.setIncoterms(exportOrder.getIncoterms());
        }
        packingList.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);

        packingList.setConsignee(getConsigneeName(exportOrder));
        packingList.setConsignmentPlace(exportOrder.getDepartureCountry());
        packingList.setFinalDestination(exportOrder.getDestinationCountry());
        packingList.setShipmentMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);


        packingList.setTotalNetWeight(calculateMaterialTotalNetWeight(shipments));
        packingList.setTotalGrossWeight(calculateMaterialTotalGrossWeight(shipments));
        packingList.setTotalPackages(calculateMaterialTotalPackages(shipments));
        packingList.setTotalMeasurement(calculateMaterialTotalVolume(shipments));

        packingList.setRemark(exportOrder.getRemark());
        packingList.setItems(generateMaterialPackingListItems(mergedShipments));

        return packingList;
    }

    private ExportPackingList generateBulkExportPackingList(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<BulkShipment> shipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(BulkShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        List<BulkShipment> mergedShipments = mergeBulkByItemNo(shipments);

        ExportPackingList packingList = new ExportPackingList();
        packingList.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        packingList.setPackingListNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());
        packingList.setInvoiceCurrency("USD");

        if (exportOrder.getSeller() != null) {
            packingList.setSellerName(exportOrder.getSeller().getNameEn());
            packingList.setSellerAddress(exportOrder.getSeller().getAddressEn());
        }

        packingList.setImporterName(getBuyerName(exportOrder));
        packingList.setImporterAddress(getBuyerAddress(exportOrder));
        packingList.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            packingList.setIncoterms(exportOrder.getIncoterms());
        }
        packingList.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);

        packingList.setConsignee(getConsigneeName(exportOrder));
        packingList.setConsignmentPlace(exportOrder.getDepartureCountry());
        packingList.setFinalDestination(exportOrder.getDestinationCountry());
        packingList.setShipmentMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);
        packingList.setShipDate(bulkShipmentOrder != null ? bulkShipmentOrder.getShipmentDate() : null);
        packingList.setConsigneeCustomer(bulkShipmentOrder != null ? bulkShipmentOrder.getCustomer() : null);

        packingList.setTotalNetWeight(calculateBulkTotalNetWeight(shipments));
        packingList.setTotalGrossWeight(calculateBulkTotalGrossWeight(shipments));
        packingList.setTotalPackages(calculateBulkTotalPackages(shipments));
        packingList.setTotalMeasurement(calculateBulkTotalVolume(shipments));

        packingList.setRemark(exportOrder.getRemark());
        packingList.setItems(generateBulkPackingListItems(mergedShipments));

        return packingList;
    }

    private List<ExportPackingListItem> generateMaterialPackingListItems(List<MaterialExport> shipments) {
        return shipments.stream().map(shipment -> {
            ExportPackingListItem item = new ExportPackingListItem();
            item.setMaterialExportId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String descriptionEn = null;
            String unitEn = null;
            String composition = null;
            String width = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                descriptionEn = material.getInvoiceNameEn();
                unitEn = material.getBaseUnit();
                composition = material.getComposition();
                width = material.getSpecification();
            }

            if (shipment.getStyle() != null && descriptionEn == null) {
                descriptionEn = shipment.getStyle().getStyleName();
            }

            item.setDescriptionEn(descriptionEn);
            item.setUnitEn(unitEn);
            item.setComposition(composition);
            item.setWidth(width);

            item.setQuantity(shipment.getExportQuantity());
            item.setNetWeight(shipment.getTotalNetWeight());
            item.setGrossWeight(shipment.getTotalGrossWeight());
            item.setMeasurement(shipment.getTotalVolume());
            item.setPackageCount(shipment.getTotalPackages());

            return item;
        }).toList();
    }

    private List<ExportPackingListItem> generateBulkPackingListItems(List<BulkShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportPackingListItem item = new ExportPackingListItem();
            item.setBulkShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String descriptionEn = null;
            String unitEn = null;

            // 规则：优先使用款式名称作为描述
            if (shipment.getStyle() != null) {
                descriptionEn = shipment.getStyle().getStyleName();
                unitEn = shipment.getStyle().getGarmentUnit();
            }

            item.setDescriptionEn(descriptionEn);
            item.setUnitEn(unitEn);

            item.setQuantity(BigDecimal.valueOf(shipment.getShipQuantity()));
            item.setNetWeight(shipment.getTotalNetWeight());
            item.setGrossWeight(shipment.getTotalGrossWeight());
            item.setMeasurement(shipment.getTotalVolume());
            item.setPackageCount(shipment.getCartonQuantity());

            BulkOrder bulkOrder = shipment.getBulkOrder();
            if (bulkOrder != null) {
                item.setPo(bulkOrder.getPo());
                item.setPoItem(bulkOrder.getPoItem());
            }

            return item;
        }).toList();
    }

    public ExportContract generateExportContract(ExportOrder exportOrder) {
        // 规则：根据货物类型选择不同的生成逻辑
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            return generateMaterialExportContract(exportOrder);
        } else {
            return generateBulkExportContract(exportOrder);
        }
    }

    private ExportContract generateMaterialExportContract(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<MaterialExport> shipments = materialExportRepository.findByExportOrderId(exportOrder.getId()).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .sorted(Comparator.comparing(MaterialExport::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<MaterialExport> mergedShipments = mergeByItemNo(shipments);

        ExportContract contract = new ExportContract();
        contract.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        contract.setContractNo(getInvoiceNo(exportOrder));
        contract.setContractDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            contract.setSeller(exportOrder.getSeller().getNameEn());
        }

        contract.setBuyer(getBuyerName(exportOrder));
        contract.setExportDate(exportOrder.getExportDate());
        contract.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);
        contract.setTotalAmount(calculateMaterialTotalAmount(shipments));
        contract.setRemark(exportOrder.getRemark());
        contract.setItems(generateMaterialContractItems(mergedShipments));
        contract.setLoadingPort(exportOrder.getDepartureCountry());
        contract.setDestination(exportOrder.getDestinationCountry());
        contract.setDeliveryDate(Objects.isNull(exportOrder.getExportDate()) ? null : exportOrder.getExportDate().plusDays(20));
        contract.setIncoterms(exportOrder.getIncoterms());

        return contract;
    }

    private ExportContract generateBulkExportContract(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<BulkShipment> shipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(BulkShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        List<BulkShipment> mergedShipments = mergeBulkByItemNo(shipments);

        ExportContract contract = new ExportContract();
        contract.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);
        contract.setContractNo(getInvoiceNo(exportOrder));
        contract.setContractDate(bulkShipmentOrder != null && bulkShipmentOrder.getShipmentDate() != null ? bulkShipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            contract.setSeller(exportOrder.getSeller().getNameEn());
            contract.setSellerCn(exportOrder.getSeller().getName());
            contract.setSellerAddress(exportOrder.getSeller().getAddressEn());
        }

        contract.setBuyer(getBuyerName(exportOrder));
        contract.setExportDate(exportOrder.getExportDate());
        contract.setPaymentTerms(bulkShipmentOrder != null ? bulkShipmentOrder.getPaymentMethod() : null);
        contract.setTotalAmount(calculateBulkTotalAmount(shipments));
        contract.setRemark(exportOrder.getRemark());
        contract.setItems(generateBulkContractItems(mergedShipments));

        return contract;
    }

    private List<ExportContractItem> generateMaterialContractItems(List<MaterialExport> shipments) {
        return shipments.stream().map(shipment -> {
            ExportContractItem item = new ExportContractItem();
            item.setMaterialExportId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String itemDescription = null;
            String unit = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                itemDescription = material.getInvoiceNameEn();
                unit = material.getCustomsUnit();
            }

            if (shipment.getStyle() != null && itemDescription == null) {
                itemDescription = shipment.getStyle().getStyleName();
            }

            item.setItemDescription(itemDescription);
            item.setUnit(unit);

            item.setQuantity(shipment.getExportQuantity());
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());

            return item;
        }).toList();
    }

    private List<ExportContractItem> generateBulkContractItems(List<BulkShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportContractItem item = new ExportContractItem();
            item.setBulkShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String itemDescription = null;
            String unit = null;

            // 规则：优先使用款式名称作为商品名称
            if (shipment.getStyle() != null) {
                itemDescription = shipment.getStyle().getStyleName();
                unit = shipment.getStyle().getGarmentUnit();
            }

            item.setItemDescription(itemDescription);
            item.setUnit(unit);

            item.setQuantity(BigDecimal.valueOf(shipment.getShipQuantity()));
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());

            BulkOrder bulkOrder = shipment.getBulkOrder();
            if (bulkOrder != null) {
                item.setPo(bulkOrder.getPo());
                item.setPoItem(bulkOrder.getPoItem());
            }

            return item;
        }).toList();
    }

    public ExportDeclaration generateExportDeclaration(ExportOrder exportOrder) {
        // 规则：根据货物类型选择不同的生成逻辑
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            return generateMaterialExportDeclaration(exportOrder);
        } else {
            return generateBulkExportDeclaration(exportOrder);
        }
    }

    private ExportDeclaration generateMaterialExportDeclaration(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<MaterialExport> shipments = materialExportRepository.findByExportOrderId(exportOrder.getId()).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .sorted(Comparator.comparing(MaterialExport::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<MaterialExport> mergedShipments = mergeByItemNo(shipments);

        ExportDeclaration declaration = new ExportDeclaration();
        declaration.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);

        if (bulkShipmentOrder != null && bulkShipmentOrder.getNo() != null) {
            declaration.setNo(bulkShipmentOrder.getNo().toString());
            declaration.setCustomsNo(bulkShipmentOrder.getNo().toString());
        }

        if (exportOrder.getSeller() != null) {
            declaration.setDomesticSender(exportOrder.getSeller().getName());
            declaration.setDomesticSenderCode(exportOrder.getSeller().getUnifiedCode());
            declaration.setProductionUnit(exportOrder.getSeller().getName());
            declaration.setProductionUnitCode(exportOrder.getSeller().getUnifiedCode());
        }

        declaration.setOverseasReceiver(getConsigneeName(exportOrder));

        declaration.setExportDate(exportOrder.getExportDate());
        declaration.setContractNo(getInvoiceNo(exportOrder));
        declaration.setTransportMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);

        if (exportOrder.getIncoterms() != null) {
            declaration.setDealMode(exportOrder.getIncoterms());
        }

        declaration.setGrossWeight(calculateMaterialTotalGrossWeight(shipments));
        declaration.setNetWeight(calculateMaterialTotalNetWeight(shipments));
        declaration.setPackageCount(calculateMaterialTotalPackages(shipments));

        declaration.setRemark(exportOrder.getRemark());
        declaration.setItems(generateMaterialDeclarationItems(mergedShipments));

        return declaration;
    }

    private ExportDeclaration generateBulkExportDeclaration(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<BulkShipment> shipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(BulkShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        List<BulkShipment> mergedShipments = mergeBulkByItemNo(shipments);

        ExportDeclaration declaration = new ExportDeclaration();
        declaration.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);

        if (bulkShipmentOrder != null && bulkShipmentOrder.getNo() != null) {
            declaration.setNo(bulkShipmentOrder.getNo().toString());
            declaration.setCustomsNo(bulkShipmentOrder.getNo().toString());
        }

        if (exportOrder.getSeller() != null) {
            declaration.setDomesticSender(exportOrder.getSeller().getName());
            declaration.setDomesticSenderCode(exportOrder.getSeller().getUnifiedCode());
            declaration.setProductionUnit(exportOrder.getSeller().getName());
            declaration.setProductionUnitCode(exportOrder.getSeller().getUnifiedCode());
        }

        declaration.setOverseasReceiver(getConsigneeName(exportOrder));

        declaration.setExportDate(exportOrder.getExportDate());
        declaration.setContractNo(getInvoiceNo(exportOrder));
        declaration.setTransportMode(bulkShipmentOrder != null ? bulkShipmentOrder.getTransportType() : null);

        if (exportOrder.getIncoterms() != null) {
            declaration.setDealMode(exportOrder.getIncoterms());
        }

        declaration.setGrossWeight(calculateBulkTotalGrossWeight(shipments));
        declaration.setNetWeight(calculateBulkTotalNetWeight(shipments));
        declaration.setPackageCount(calculateBulkTotalPackages(shipments));

        declaration.setRemark(exportOrder.getRemark());
        declaration.setItems(generateBulkDeclarationItems(mergedShipments));

        return declaration;
    }

    private List<ExportDeclarationItem> generateMaterialDeclarationItems(List<MaterialExport> shipments) {
        return shipments.stream().map(shipment -> {
            ExportDeclarationItem item = new ExportDeclarationItem();
            item.setMaterialExportId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String hsCode = null;
            String goodsName = null;
            String goodsNameEn = null;
            String goodsSpec = null;
            String declareUnit = null;
            String composition = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                hsCode = material.getHsCode();
                goodsName = material.getInvoiceName();
                goodsNameEn = material.getInvoiceNameEn();
                goodsSpec = material.getGdsModelDesc();
                declareUnit = material.getCustomsUnit();
                composition = material.getComposition();
            }

            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }

            item.setHsCode(hsCode);
            item.setGoodsName(goodsName);
            item.setGoodsNameEn(goodsNameEn);
            item.setGoodsSpec(goodsSpec);
            item.setDeclareUnit(declareUnit);
            item.setDomesticSource(shipment.getInlandOrigin());
            item.setComposition(composition);

            item.setDeclareQty(shipment.getExportQuantity());
            item.setDeclarePrice(shipment.getCustomsUnitPrice());
            item.setDeclareTotalPrice(shipment.getTotalAmount());
            item.setCurrency("USD");
            item.setOriginCountry("CHINA");
            item.setFinalCountry("CHINA");

            return item;
        }).toList();
    }

    private List<ExportDeclarationItem> generateBulkDeclarationItems(List<BulkShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportDeclarationItem item = new ExportDeclarationItem();
            item.setBulkShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String hsCode = null;
            String goodsName = null;
            String goodsSpec = null;
            String declareUnit = null;

            // 规则：优先使用款式名称作为商品名称
            if (shipment.getStyle() != null) {
                goodsName = shipment.getStyle().getStyleName();
                goodsSpec = shipment.getStyle().getGdsModelDesc() +" | " + shipment.getStyle().getStyleDescription();
                declareUnit = shipment.getStyle().getGarmentUnit();
            }

            // 规则：优先使用出货单上的 HS 编码
            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }

            item.setHsCode(hsCode);
            item.setGoodsName(goodsName);
            item.setGoodsSpec(goodsSpec);
            item.setDeclareUnit(declareUnit);
            item.setDomesticSource(shipment.getInlandOrigin());

            item.setDeclareQty(BigDecimal.valueOf(shipment.getShipQuantity()));
            item.setDeclarePrice(shipment.getCustomsUnitPrice());
            item.setDeclareTotalPrice(shipment.getTotalAmount());
            item.setCurrency("USD");
            item.setOriginCountry("CHINA");
            item.setFinalCountry("CHINA");

            BulkOrder bulkOrder = shipment.getBulkOrder();
            if (bulkOrder != null) {
                item.setPo(bulkOrder.getPo());
                item.setPoItem(bulkOrder.getPoItem());
                item.setComposition(bulkOrder.getMainFabric());
            }

            return item;
        }).toList();
    }

    private String getBuyerName(ExportOrder exportOrder) {
        if (exportOrder.getBuyerType() == null) return null;
        return switch (exportOrder.getBuyerType()) {
            case CUSTOMER -> exportOrder.getBuyerCustomer() != null ? exportOrder.getBuyerCustomer().getNameEn() : null;
            case COMPANY -> exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getNameEn() : null;
            case FACTORY -> exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getNameEn() : null;
        };
    }

    private String getBuyerAddress(ExportOrder exportOrder) {
        if (exportOrder.getBuyerType() == null) return null;
        return switch (exportOrder.getBuyerType()) {
            case CUSTOMER -> exportOrder.getBuyerCustomer() != null ? exportOrder.getBuyerCustomer().getAddressEn() : null;
            case COMPANY -> exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getAddressEn() : null;
            case FACTORY -> exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getAddressEn() : null;
        };
    }

    private String getBuyerTin(ExportOrder exportOrder) {
        if (exportOrder.getBuyerType() == null) return null;
        return switch (exportOrder.getBuyerType()) {
            case CUSTOMER -> null;
            case COMPANY -> exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getUnifiedCode() : null;
            case FACTORY -> exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getTaxNumber() : null;
        };
    }

    private String getConsigneeName(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        return bulkShipmentOrder != null && bulkShipmentOrder.getCustomer() != null ? bulkShipmentOrder.getCustomer().getName() : null;
    }

    private String getInvoiceNo(ExportOrder exportOrder) {
        List<String> invoiceNos = exportOrder.getInvoiceNos();
        if (invoiceNos != null && !invoiceNos.isEmpty()) {
            return invoiceNos.get(0);
        }else if (exportOrder.getBulkShipmentOrder() != null && StringUtils.isNotBlank(exportOrder.getBulkShipmentOrder().getInvoiceNo())){
            return exportOrder.getBulkShipmentOrder().getInvoiceNo();
        }
        return null;
    }

    private BigDecimal calculateMaterialTotalNetWeight(List<MaterialExport> shipments) {
        return shipments.stream()
            .map(MaterialExport::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateBulkTotalNetWeight(List<BulkShipment> shipments) {
        return shipments.stream()
            .map(BulkShipment::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateMaterialTotalGrossWeight(List<MaterialExport> shipments) {
        return shipments.stream()
            .map(MaterialExport::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateBulkTotalGrossWeight(List<BulkShipment> shipments) {
        return shipments.stream()
            .map(BulkShipment::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Integer calculateMaterialTotalPackages(List<MaterialExport> shipments) {
        return shipments.stream()
            .map(MaterialExport::getTotalPackages)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum);
    }

    private Integer calculateBulkTotalPackages(List<BulkShipment> shipments) {
        return shipments.stream()
            .map(BulkShipment::getCartonQuantity)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum);
    }

    private BigDecimal calculateMaterialTotalVolume(List<MaterialExport> shipments) {
        return shipments.stream()
            .map(MaterialExport::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateBulkTotalVolume(List<BulkShipment> shipments) {
        return shipments.stream()
            .map(BulkShipment::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateMaterialTotalAmount(List<MaterialExport> shipments) {
        return shipments.stream()
            .map(MaterialExport::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 合并相同项号的物料
    // 规则：null项号不合并，相同项号合并成一条
    // 公式：数量求和、单价加权平均、金额求和、重量求和、体积求和、件数求和
    private List<MaterialExport> mergeByItemNo(List<MaterialExport> shipments) {
        Map<Integer, List<MaterialExport>> grouped = new LinkedHashMap<>();

        for (var shipment : shipments) {
            Integer itemNo = shipment.getItemNo();
            if (itemNo == null) {
                continue;
            }
            grouped.computeIfAbsent(itemNo, k -> new ArrayList<>()).add(shipment);
        }

        List<MaterialExport> merged = new ArrayList<>();

        for (var entry : grouped.entrySet()) {
            List<MaterialExport> group = entry.getValue();
            if (group.isEmpty()) continue;

            MaterialExport first = group.get(0);
            MaterialExport mergedShipment = new MaterialExport();

            mergedShipment.setId(first.getId());
            mergedShipment.setItemNo(entry.getKey());
            mergedShipment.setMaterial(first.getMaterial());
            mergedShipment.setStyle(first.getStyle());
            mergedShipment.setSupplier(first.getSupplier());
            mergedShipment.setHsCode(first.getHsCode());
            mergedShipment.setBrand(first.getBrand());
            mergedShipment.setInlandOrigin(first.getInlandOrigin());
            mergedShipment.setPackagingMethod(first.getPackagingMethod());

            // 公式：数量求和 = Σ exportQuantity
            BigDecimal totalQuantity = group.stream()
                .map(MaterialExport::getExportQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setExportQuantity(totalQuantity);

            // 公式：单价加权平均 = Σ(单价×数量) / Σ数量
            BigDecimal weightedPriceSum = BigDecimal.ZERO;
            for (var s : group) {
                if (s.getCustomsUnitPrice() != null && s.getExportQuantity() != null) {
                    weightedPriceSum = weightedPriceSum.add(s.getCustomsUnitPrice().multiply(s.getExportQuantity()));
                }
            }
            if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
                mergedShipment.setCustomsUnitPrice(weightedPriceSum.divide(totalQuantity, 4, RoundingMode.HALF_UP));
            }

            // 公式：金额求和 = Σ totalAmount
            BigDecimal totalAmount = group.stream()
                .map(MaterialExport::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalAmount(totalAmount);

            // 公式：重量求和 = Σ 毛重、Σ 净重
            BigDecimal totalGrossWeight = group.stream()
                .map(MaterialExport::getTotalGrossWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalGrossWeight(totalGrossWeight);

            BigDecimal totalNetWeight = group.stream()
                .map(MaterialExport::getTotalNetWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalNetWeight(totalNetWeight);

            // 公式：体积求和 = Σ volume
            BigDecimal totalVolume = group.stream()
                .map(MaterialExport::getTotalVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalVolume(totalVolume);

            // 公式：件数求和 = Σ packages
            Integer totalPackages = group.stream()
                .map(MaterialExport::getTotalPackages)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum);
            mergedShipment.setTotalPackages(totalPackages);

            merged.add(mergedShipment);
        }

        // 添加 null 项号的物料（不合并）
        for (var shipment : shipments) {
            if (shipment.getItemNo() == null) {
                merged.add(shipment);
            }
        }

        return merged;
    }

    private BigDecimal calculateBulkTotalAmount(List<BulkShipment> shipments) {
        return shipments.stream()
            .map(BulkShipment::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 合并相同项号的成衣
    // 规则：null项号不合并，相同项号合并成一条
    // 公式：数量求和、单价加权平均、金额求和、重量求和、体积求和、件数求和
    private List<BulkShipment> mergeBulkByItemNo(List<BulkShipment> shipments) {
        Map<Integer, List<BulkShipment>> grouped = new LinkedHashMap<>();

        for (var shipment : shipments) {
            Integer itemNo = shipment.getItemNo();
            if (itemNo == null) {
                continue;
            }
            grouped.computeIfAbsent(itemNo, k -> new ArrayList<>()).add(shipment);
        }

        List<BulkShipment> merged = new ArrayList<>();

        for (var entry : grouped.entrySet()) {
            List<BulkShipment> group = entry.getValue();
            if (group.isEmpty()) continue;

            BulkShipment first = group.get(0);
            BulkShipment mergedShipment = new BulkShipment();

            mergedShipment.setId(first.getId());
            mergedShipment.setItemNo(entry.getKey());
            mergedShipment.setStyle(first.getStyle());
            mergedShipment.setBulkOrder(first.getBulkOrder());
            mergedShipment.setHsCode(first.getHsCode());
            mergedShipment.setBrand(first.getBrand());
            mergedShipment.setInlandOrigin(first.getInlandOrigin());
            mergedShipment.setPacking(first.getPacking());

            // 公式：数量求和 = Σ shipQuantity
            Integer totalQuantity = group.stream()
                .map(BulkShipment::getShipQuantity)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum);
            mergedShipment.setShipQuantity(totalQuantity);

            // 公式：单价加权平均 = Σ(单价×数量) / Σ数量
            BigDecimal weightedPriceSum = BigDecimal.ZERO;
            for (var s : group) {
                if (s.getCustomsUnitPrice() != null && s.getShipQuantity() != null) {
                    weightedPriceSum = weightedPriceSum.add(s.getCustomsUnitPrice().multiply(BigDecimal.valueOf(s.getShipQuantity())));
                }
            }
            if (totalQuantity > 0) {
                mergedShipment.setCustomsUnitPrice(weightedPriceSum.divide(BigDecimal.valueOf(totalQuantity), 4, RoundingMode.HALF_UP));
            }

            // 公式：金额求和 = Σ totalAmount
            BigDecimal totalAmount = group.stream()
                .map(BulkShipment::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalAmount(totalAmount);

            // 公式：重量求和 = Σ 毛重、Σ 净重
            BigDecimal totalGrossWeight = group.stream()
                .map(BulkShipment::getTotalGrossWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalGrossWeight(totalGrossWeight);

            BigDecimal totalNetWeight = group.stream()
                .map(BulkShipment::getTotalNetWeight)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalNetWeight(totalNetWeight);

            // 公式：体积求和 = Σ volume
            BigDecimal totalVolume = group.stream()
                .map(BulkShipment::getTotalVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            mergedShipment.setTotalVolume(totalVolume);

            // 公式：件数求和 = Σ cartonQuantity
            Integer totalPackages = group.stream()
                .map(BulkShipment::getCartonQuantity)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum);
            mergedShipment.setCartonQuantity(totalPackages);

            merged.add(mergedShipment);
        }

        // 添加 null 项号的成衣（不合并）
        for (var shipment : shipments) {
            if (shipment.getItemNo() == null) {
                merged.add(shipment);
            }
        }

        return merged;
    }

    public Workbook generateExportExcel(ExportOrder exportOrder) throws IOException {
        TemplateExportParams params = getTemplateExportParams(exportOrder);

        // 规则：多 sheet 导出必须按 sheet 索引组织数据
        Map<Integer, Map<String, Object>> data = new HashMap<>();

        // Sheet 0 - 发票
        ExportInvoice invoice = generateExportInvoice(exportOrder);
        Map<String, Object> invoiceData = new HashMap<>();
        invoiceData.put("invoiceNo", invoice.getInvoiceNo());
        invoiceData.put("invoiceDate", invoice.getInvoiceDate());
        invoiceData.put("sellerName", invoice.getSellerName());
        invoiceData.put("sellerAddress", invoice.getSellerAddress());
        invoiceData.put("importerName", invoice.getImporterName());
        invoiceData.put("importerAddress", invoice.getImporterAddress());
        invoiceData.put("importerTin", invoice.getImporterTin());
        invoiceData.put("incoterms", invoice.getIncoterms());
        invoiceData.put("paymentTerms", invoice.getPaymentTerms());
        invoiceData.put("currency", invoice.getCurrency());
        invoiceData.put("bankerName", invoice.getBankerName());
        invoiceData.put("bankerAddress", invoice.getBankerAddress());
        invoiceData.put("totalAmount", invoice.getTotalAmount());
        invoiceData.put("remark", invoice.getRemark());
        invoiceData.put("consignmentPlace", invoice.getConsignmentPlace());
        invoiceData.put("finalDestination", invoice.getFinalDestination());
        invoiceData.put("shipmentMode", invoice.getShipmentMode());
        invoiceData.put("items", invoice.getItems());
        invoiceData.put("consigneeName", invoice.getConsigneeCustomer().getNameEn());
        invoiceData.put("consigneeAddress", invoice.getConsigneeCustomer().getAddressEn());
        invoiceData.put("shipDate", invoice.getShipDate());
        data.put(0, invoiceData);

        // Sheet 1 - 箱单
        ExportPackingList packingList = generateExportPackingList(exportOrder);
        Map<String, Object> packingData = new HashMap<>();
        packingData.put("packingListNo", packingList.getPackingListNo());
        packingData.put("invoiceNo", packingList.getInvoiceNo());
        packingData.put("invoiceDate", packingList.getInvoiceDate());
        packingData.put("invoiceCurrency", packingList.getInvoiceCurrency());
        packingData.put("sellerName", packingList.getSellerName());
        packingData.put("sellerAddress", packingList.getSellerAddress());
        packingData.put("importerName", packingList.getImporterName());
        packingData.put("importerAddress", packingList.getImporterAddress());
        packingData.put("importerTin", packingList.getImporterTin());
        packingData.put("incoterms", packingList.getIncoterms());
        packingData.put("paymentTerms", packingList.getPaymentTerms());
        packingData.put("consignee", packingList.getConsignee());
        packingData.put("totalNetWeight", packingList.getTotalNetWeight());
        packingData.put("totalGrossWeight", packingList.getTotalGrossWeight());
        packingData.put("totalPackages", packingList.getTotalPackages());
        packingData.put("totalMeasurement", packingList.getTotalMeasurement());
        packingData.put("remark", packingList.getRemark());
        packingData.put("items", packingList.getItems());
        packingData.put("consignmentPlace", packingList.getConsignmentPlace());
        packingData.put("finalDestination", packingList.getFinalDestination());
        packingData.put("shipmentMode", packingList.getShipmentMode());
        packingData.put("shipDate", packingList.getShipDate());
        packingData.put("consigneeName", packingList.getConsigneeCustomer().getNameEn());
        packingData.put("consigneeAddress", packingList.getConsigneeCustomer().getAddressEn());
        data.put(1, packingData);

        // Sheet 2 - 报关单
        ExportDeclaration declaration = generateExportDeclaration(exportOrder);
        Map<String, Object> declarationData = new HashMap<>();
        declarationData.put("preEntryNo", declaration.getPreEntryNo());
        declarationData.put("customsNo", declaration.getCustomsNo());
        declarationData.put("domesticSender", declaration.getDomesticSender());
        declarationData.put("domesticSenderCode", declaration.getDomesticSenderCode());
        declarationData.put("productionUnit", declaration.getProductionUnit());
        declarationData.put("productionUnitCode", declaration.getProductionUnitCode());
        declarationData.put("overseasReceiver", declaration.getOverseasReceiver());
        declarationData.put("exportDate", declaration.getExportDate());
        declarationData.put("contractNo", declaration.getContractNo());
        declarationData.put("transportMode", declaration.getTransportMode());
        declarationData.put("dealMode", declaration.getDealMode());
        declarationData.put("grossWeight", declaration.getGrossWeight());
        declarationData.put("netWeight", declaration.getNetWeight());
        declarationData.put("packageCount", declaration.getPackageCount());
        declarationData.put("remark", declaration.getRemark());
        declarationData.put("items", declaration.getItems());
        data.put(2, declarationData);

        // Sheet 3 - 合同
        ExportContract contract = generateExportContract(exportOrder);
        Map<String, Object> contractData = new HashMap<>();
        contractData.put("contractNo", contract.getContractNo());
        contractData.put("contractDate", contract.getContractDate());
        contractData.put("seller", contract.getSeller());
        contractData.put("buyer", contract.getBuyer());
        contractData.put("exportDate", contract.getExportDate());
        contractData.put("incoterms", contract.getIncoterms());
        contractData.put("paymentTerms", contract.getPaymentTerms());
        contractData.put("totalAmount", contract.getTotalAmount());
        contractData.put("remark", contract.getRemark());
        contractData.put("items", contract.getItems());
        contractData.put("loadingPort", contract.getLoadingPort());
        contractData.put("destination", contract.getDestination());
        contractData.put("deliveryDate", contract.getDeliveryDate());
        contractData.put("sellerCn", contract.getSellerCn());
        contractData.put("sellerAddress", contract.getSellerAddress());
        data.put(3, contractData);

        // Sheet 4 - 申报要素
        ExportDeclarationElement declarationElement = generateDeclarationElement(exportOrder);
        Map<String, Object> elementData = new HashMap<>();
        elementData.put("no", declarationElement.getNo());
        elementData.put("customsNo", declarationElement.getCustomsNo());
        elementData.put("domesticSender", declarationElement.getDomesticSender());
        elementData.put("domesticSenderCode", declarationElement.getDomesticSenderCode());
        elementData.put("overseasReceiver", declarationElement.getOverseasReceiver());
        elementData.put("exportDate", declarationElement.getExportDate());
        elementData.put("contractNo", declarationElement.getContractNo());
        elementData.put("items", declarationElement.getItems());
        data.put(4, elementData);

        return ExcelExportUtil.exportExcel(data,params);
    }

    @NotNull
    private static TemplateExportParams getTemplateExportParams(ExportOrder exportOrder) throws IOException {
        String templatePath;
        if (exportOrder.getGoodType() == GoodType.MATERIAL){
            templatePath = "templates/shipment/MaterialExport.tpl.xlsx";
        }else{
            templatePath = "templates/shipment/BulkExport.tpl.xlsx";
        }
        ClassPathResource templateResource = new ClassPathResource(templatePath);
        TemplateExportParams params = new TemplateExportParams();
        params.setSheetNum(new Integer[]{0, 1, 2, 3, 4});
        params.setTemplateUrl(templateResource.getFile().getAbsolutePath());
        return params;
    }

    public ExportDeclarationElement generateDeclarationElement(ExportOrder exportOrder) {
        if (exportOrder.getGoodType() == GoodType.MATERIAL) {
            return generateMaterialDeclarationElement(exportOrder);
        } else {
            return generateBulkDeclarationElement(exportOrder);
        }
    }

    private ExportDeclarationElement generateMaterialDeclarationElement(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<MaterialExport> shipments = materialExportRepository.findByExportOrderId(exportOrder.getId()).stream()
            .filter(s -> !Boolean.TRUE.equals(s.getIsSupplierSelfDeclaration()))
            .sorted(Comparator.comparing(MaterialExport::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        ExportDeclarationElement element = new ExportDeclarationElement();
        element.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);

        if (bulkShipmentOrder != null && bulkShipmentOrder.getNo() != null) {
            element.setNo(bulkShipmentOrder.getNo().toString());
            element.setCustomsNo(bulkShipmentOrder.getNo().toString());
        }

        if (exportOrder.getSeller() != null) {
            element.setDomesticSender(exportOrder.getSeller().getName());
            element.setDomesticSenderCode(exportOrder.getSeller().getUnifiedCode());
        }

        element.setOverseasReceiver(getConsigneeName(exportOrder));
        element.setExportDate(exportOrder.getExportDate() != null ? exportOrder.getExportDate().toString() : null);
        element.setContractNo(getInvoiceNo(exportOrder));
        element.setItems(generateMaterialDeclarationElementItems(shipments));

        return element;
    }

    private ExportDeclarationElement generateBulkDeclarationElement(ExportOrder exportOrder) {
        BulkShipmentOrder bulkShipmentOrder = exportOrder.getBulkShipmentOrder();
        List<BulkShipment> shipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(BulkShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportDeclarationElement element = new ExportDeclarationElement();
        element.setBulkShipmentOrderId(bulkShipmentOrder != null ? bulkShipmentOrder.getId() : null);

        if (bulkShipmentOrder != null && bulkShipmentOrder.getNo() != null) {
            element.setNo(bulkShipmentOrder.getNo().toString());
            element.setCustomsNo(bulkShipmentOrder.getNo().toString());
        }

        if (exportOrder.getSeller() != null) {
            element.setDomesticSender(exportOrder.getSeller().getName());
            element.setDomesticSenderCode(exportOrder.getSeller().getUnifiedCode());
        }

        element.setOverseasReceiver(getConsigneeName(exportOrder));
        element.setExportDate(exportOrder.getExportDate() != null ? exportOrder.getExportDate().toString() : null);
        element.setContractNo(getInvoiceNo(exportOrder));
        element.setItems(generateBulkDeclarationElementItems(shipments));

        return element;
    }

    private List<ExportDeclarationElementItem> generateMaterialDeclarationElementItems(List<MaterialExport> shipments) {
        return shipments.stream().map(shipment -> {
            ExportDeclarationElementItem item = new ExportDeclarationElementItem();
            item.setMaterialExportId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                item.setHsCode(material.getHsCode());
                item.setGoodsNameCn(material.getInvoiceName());
                item.setGoodsNameEn(material.getInvoiceNameEn());
                item.setSpecification(material.getSpecification());
                item.setCompositionCn(material.getComposition());
                item.setCompositionEn(material.getCompositionEn());
                item.setTechnique(material.getTechnique());
                item.setGdsModelDesc(material.getGdsModelDesc());
                item.setCustomsUnit(material.getCustomsUnit());
                item.setPurchaseUnit(material.getPurchaseUnit());
                item.setBaseUnit(material.getBaseUnit());
                item.setSupplierArticle(material.getSupplierArticle());
                item.setInternalArticle(material.getInternalArticle());
                item.setCustomerArticle(material.getCustomerArticle());
                item.setColorCn(material.getColor());
                item.setColorEn(material.getColorEn());
                item.setConstruction(material.getConstruction());
                item.setDensity(material.getDensity());
                item.setWeight(material.getWeight());
                item.setDomesticSource(shipment.getInlandOrigin());
            }

            if (shipment.getHsCode() != null) {
                item.setHsCode(shipment.getHsCode());
            }

            return item;
        }).toList();
    }

    private List<ExportDeclarationElementItem> generateBulkDeclarationElementItems(List<BulkShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportDeclarationElementItem item = new ExportDeclarationElementItem();
            item.setBulkShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            if (shipment.getStyle() != null) {
                var style = shipment.getStyle();
                item.setHsCode(style.getHsCode());
                item.setGoodsNameCn(style.getStyleName());
                item.setGoodsNameEn("申报要素 第" + item.getItemNo() + "项：" + shipment.getShipQuantity() + shipment.getStyle().getGarmentUnit());
                item.setGdsModelDesc(style.getGdsModelDesc());

            }

            if (shipment.getHsCode() != null) {
                item.setHsCode(shipment.getHsCode());
            }

            BulkOrder bulkOrder = shipment.getBulkOrder();
            if (bulkOrder != null) {
                item.setPo(bulkOrder.getPo());
                item.setCompositionCn(bulkOrder.getMainComposition());
            }

            return item;
        }).toList();
    }
}
