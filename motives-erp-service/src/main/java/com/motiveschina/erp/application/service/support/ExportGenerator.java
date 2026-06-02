package com.motiveschina.erp.application.service.support;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.motiveschina.erp.application.model.doc.ExportContract;
import com.motiveschina.erp.application.model.doc.ExportContractItem;
import com.motiveschina.erp.application.model.doc.ExportDeclaration;
import com.motiveschina.erp.application.model.doc.ExportDeclarationItem;
import com.motiveschina.erp.application.model.doc.ExportInvoice;
import com.motiveschina.erp.application.model.doc.ExportInvoiceItem;
import com.motiveschina.erp.application.model.doc.ExportPackingList;
import com.motiveschina.erp.application.model.doc.ExportPackingListItem;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipmentRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ExportGenerator {

    private final MaterialShipmentRepository materialShipmentRepository;

    public ExportInvoice generateExportInvoice(ExportOrder exportOrder) {
        ShipmentOrder shipmentOrder = exportOrder.getShipmentOrder();
        List<MaterialShipment> shipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportInvoice invoice = new ExportInvoice();
        invoice.setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null);
        invoice.setInvoiceNo(getInvoiceNo(exportOrder));
        invoice.setInvoiceDate(shipmentOrder != null && shipmentOrder.getShipmentDate() != null ? shipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            invoice.setSellerName(exportOrder.getSeller().getName());
            invoice.setSellerAddress(exportOrder.getSeller().getAddress());
            invoice.setBankerName(exportOrder.getSeller().getBankName());
            invoice.setBankerAddress(exportOrder.getSeller().getBankAddress());
        }

        invoice.setImporterName(getBuyerName(exportOrder));
        invoice.setImporterAddress(getBuyerAddress(exportOrder));
        invoice.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            invoice.setIncoterms(exportOrder.getIncoterms());
        }
        invoice.setPaymentTerms(shipmentOrder != null ? shipmentOrder.getPaymentMethod() : null);
        invoice.setCurrency("USD");
        invoice.setRemark(exportOrder.getRemark());

        invoice.setTotalAmount(calculateTotalAmount(shipments));
        invoice.setItems(generateInvoiceItems(shipments));

        return invoice;
    }

    private List<ExportInvoiceItem> generateInvoiceItems(List<MaterialShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportInvoiceItem item = new ExportInvoiceItem();
            item.setMaterialShipmentId(shipment.getId());
            item.setItemNo(shipment.getItemNo());

            String descriptionEn = null;
            String hsCode = null;
            String goodsNameCn = null;
            String unitCn = null;
            String unitEn = null;
            String composition = null;
            String width = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                descriptionEn = material.getInvoiceNameEn();
                hsCode = material.getHsCode();
                goodsNameCn = material.getInvoiceName();
                unitCn = material.getCustomsUnit();
                unitEn = material.getBaseUnit();
                composition = material.getComposition();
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
            item.setComposition(composition);
            item.setWidth(width);
            item.setOriginCountry("CHINA");

            item.setQuantity(shipment.getExportQuantity());
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());

            return item;
        }).toList();
    }

    public ExportPackingList generateExportPackingList(ExportOrder exportOrder) {
        ShipmentOrder shipmentOrder = exportOrder.getShipmentOrder();
        List<MaterialShipment> shipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportPackingList packingList = new ExportPackingList();
        packingList.setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null);
        packingList.setPackingListNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceNo(getInvoiceNo(exportOrder));
        packingList.setInvoiceDate(shipmentOrder != null && shipmentOrder.getShipmentDate() != null ? shipmentOrder.getShipmentDate() : LocalDate.now());
        packingList.setInvoiceCurrency("USD");

        if (exportOrder.getSeller() != null) {
            packingList.setSellerName(exportOrder.getSeller().getName());
            packingList.setSellerAddress(exportOrder.getSeller().getAddress());
        }

        packingList.setImporterName(getBuyerName(exportOrder));
        packingList.setImporterAddress(getBuyerAddress(exportOrder));
        packingList.setImporterTin(getBuyerTin(exportOrder));

        if (exportOrder.getIncoterms() != null) {
            packingList.setIncoterms(exportOrder.getIncoterms());
        }
        packingList.setPaymentTerms(shipmentOrder != null ? shipmentOrder.getPaymentMethod() : null);

        packingList.setConsignee(getConsigneeName(exportOrder));

        packingList.setTotalNetWeight(calculateTotalNetWeight(shipments));
        packingList.setTotalGrossWeight(calculateTotalGrossWeight(shipments));
        packingList.setTotalPackages(calculateTotalPackages(shipments));
        packingList.setTotalMeasurement(calculateTotalVolume(shipments));

        packingList.setRemark(exportOrder.getRemark());
        packingList.setItems(generatePackingListItems(shipments));

        return packingList;
    }

    private List<ExportPackingListItem> generatePackingListItems(List<MaterialShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportPackingListItem item = new ExportPackingListItem();
            item.setMaterialShipmentId(shipment.getId());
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

    public ExportContract generateExportContract(ExportOrder exportOrder) {
        ShipmentOrder shipmentOrder = exportOrder.getShipmentOrder();
        List<MaterialShipment> shipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportContract contract = new ExportContract();
        contract.setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null);
        contract.setContractNo(getInvoiceNo(exportOrder));
        contract.setContractDate(shipmentOrder != null && shipmentOrder.getShipmentDate() != null ? shipmentOrder.getShipmentDate() : LocalDate.now());

        if (exportOrder.getSeller() != null) {
            contract.setSeller(exportOrder.getSeller().getName());
        }

        contract.setBuyer(getBuyerName(exportOrder));
        contract.setExportDate(exportOrder.getExportDate());
        contract.setPaymentTerms(shipmentOrder != null ? shipmentOrder.getPaymentMethod() : null);
        contract.setTotalAmount(calculateTotalAmount(shipments));
        contract.setRemark(exportOrder.getRemark());
        contract.setItems(generateContractItems(shipments));

        return contract;
    }

    private List<ExportContractItem> generateContractItems(List<MaterialShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportContractItem item = new ExportContractItem();
            item.setMaterialShipmentId(shipment.getId());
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

    public ExportDeclaration generateExportDeclaration(ExportOrder exportOrder) {
        ShipmentOrder shipmentOrder = exportOrder.getShipmentOrder();
        List<MaterialShipment> shipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportDeclaration declaration = new ExportDeclaration();
        declaration.setShipmentOrderId(shipmentOrder != null ? shipmentOrder.getId() : null);

        if (shipmentOrder != null && shipmentOrder.getNo() != null) {
            declaration.setNo(shipmentOrder.getNo().toString());
            declaration.setCustomsNo(shipmentOrder.getNo().toString());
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
        declaration.setTransportMode(shipmentOrder != null ? shipmentOrder.getTransportType() : null);

        if (exportOrder.getIncoterms() != null) {
            declaration.setDealMode(exportOrder.getIncoterms());
        }

        declaration.setGrossWeight(calculateTotalGrossWeight(shipments));
        declaration.setNetWeight(calculateTotalNetWeight(shipments));
        declaration.setPackageCount(calculateTotalPackages(shipments));

        declaration.setRemark(exportOrder.getRemark());
        declaration.setItems(generateDeclarationItems(shipments));

        return declaration;
    }

    private List<ExportDeclarationItem> generateDeclarationItems(List<MaterialShipment> shipments) {
        return shipments.stream().map(shipment -> {
            ExportDeclarationItem item = new ExportDeclarationItem();
            item.setMaterialShipmentId(shipment.getId());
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

    private String getBuyerName(ExportOrder exportOrder) {
        if (exportOrder.getBuyerType() == null) return null;
        return switch (exportOrder.getBuyerType()) {
            case CUSTOMER -> exportOrder.getBuyerCustomer() != null ? exportOrder.getBuyerCustomer().getName() : null;
            case COMPANY -> exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getName() : null;
            case FACTORY -> exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getName() : null;
        };
    }

    private String getBuyerAddress(ExportOrder exportOrder) {
        if (exportOrder.getBuyerType() == null) return null;
        return switch (exportOrder.getBuyerType()) {
            case CUSTOMER -> exportOrder.getBuyerCustomer() != null ? exportOrder.getBuyerCustomer().getAddress() : null;
            case COMPANY -> exportOrder.getBuyerCompany() != null ? exportOrder.getBuyerCompany().getAddress() : null;
            case FACTORY -> exportOrder.getBuyerFactory() != null ? exportOrder.getBuyerFactory().getAddress() : null;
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
        ShipmentOrder shipmentOrder = exportOrder.getShipmentOrder();
        if (shipmentOrder == null || shipmentOrder.getConsigneeType() == null) return null;
        return switch (shipmentOrder.getConsigneeType()) {
            case CUSTOMER -> shipmentOrder.getConsigneeCustomer() != null ? shipmentOrder.getConsigneeCustomer().getName() : null;
            case FACTORY -> shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getName() : null;
        };
    }

    private String getInvoiceNo(ExportOrder exportOrder) {
        List<String> invoiceNos = exportOrder.getInvoiceNos();
        if (invoiceNos != null && !invoiceNos.isEmpty()) {
            return invoiceNos.get(0);
        }
        return null;
    }

    private BigDecimal calculateTotalNetWeight(List<MaterialShipment> shipments) {
        return shipments.stream()
            .map(MaterialShipment::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalGrossWeight(List<MaterialShipment> shipments) {
        return shipments.stream()
            .map(MaterialShipment::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Integer calculateTotalPackages(List<MaterialShipment> shipments) {
        return shipments.stream()
            .map(MaterialShipment::getTotalPackages)
            .filter(Objects::nonNull)
            .reduce(0, (a, b) -> a + b);
    }

    private BigDecimal calculateTotalVolume(List<MaterialShipment> shipments) {
        return shipments.stream()
            .map(MaterialShipment::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalAmount(List<MaterialShipment> shipments) {
        return shipments.stream()
            .map(MaterialShipment::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Workbook generateExportExcel(ExportOrder exportOrder) throws IOException {
        ClassPathResource templateResource = new ClassPathResource("templates/shipment/MaterialExport.tpl.xlsx");
        InputStream templateStream = templateResource.getInputStream();
        TemplateExportParams params = new TemplateExportParams(templateStream);

        Map<String, Object> data = new HashMap<>();

        ExportInvoice invoice = generateExportInvoice(exportOrder);
        data.put("invoiceNo", invoice.getInvoiceNo());
        data.put("invoiceDate", invoice.getInvoiceDate());
        data.put("sellerName", invoice.getSellerName());
        data.put("sellerAddress", invoice.getSellerAddress());
        data.put("importerName", invoice.getImporterName());
        data.put("importerAddress", invoice.getImporterAddress());
        data.put("importerTin", invoice.getImporterTin());
        data.put("incoterms", invoice.getIncoterms());
        data.put("paymentTerms", invoice.getPaymentTerms());
        data.put("currency", invoice.getCurrency());
        data.put("bankerName", invoice.getBankerName());
        data.put("bankerAddress", invoice.getBankerAddress());
        data.put("totalAmount", invoice.getTotalAmount());
        data.put("remark", invoice.getRemark());
        data.put("items", invoice.getItems());

        ExportPackingList packingList = generateExportPackingList(exportOrder);
        data.put("packingListNo", packingList.getPackingListNo());
        data.put("totalNetWeight", packingList.getTotalNetWeight());
        data.put("totalGrossWeight", packingList.getTotalGrossWeight());
        data.put("totalPackages", packingList.getTotalPackages());
        data.put("totalMeasurement", packingList.getTotalMeasurement());
        data.put("consignee", packingList.getConsignee());
        data.put("packingItems", packingList.getItems());

        ExportContract contract = generateExportContract(exportOrder);
        data.put("contractNo", contract.getContractNo());
        data.put("contractDate", contract.getContractDate());
        data.put("seller", contract.getSeller());
        data.put("buyer", contract.getBuyer());
        data.put("exportDate", contract.getExportDate());
        data.put("contractTotalAmount", contract.getTotalAmount());
        data.put("contractItems", contract.getItems());

        ExportDeclaration declaration = generateExportDeclaration(exportOrder);
        data.put("preEntryNo", declaration.getPreEntryNo());
        data.put("customsNo", declaration.getCustomsNo());
        data.put("domesticSender", declaration.getDomesticSender());
        data.put("domesticSenderCode", declaration.getDomesticSenderCode());
        data.put("overseasReceiver", declaration.getOverseasReceiver());
        data.put("exportDate", declaration.getExportDate());
        data.put("transportMode", declaration.getTransportMode());
        data.put("dealMode", declaration.getDealMode());
        data.put("declarationGrossWeight", declaration.getGrossWeight());
        data.put("declarationNetWeight", declaration.getNetWeight());
        data.put("declarationPackageCount", declaration.getPackageCount());
        data.put("declarationItems", declaration.getItems());

        return ExcelExportUtil.exportExcel(params, data);
    }
}
