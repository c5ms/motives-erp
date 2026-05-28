package com.motiveschina.erp.application.service.support;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.motiveschina.erp.application.service.shipment.ExportContract;
import com.motiveschina.erp.application.service.shipment.ExportContractItem;
import com.motiveschina.erp.application.service.shipment.ExportDeclaration;
import com.motiveschina.erp.application.service.shipment.ExportDeclarationItem;
import com.motiveschina.erp.application.service.shipment.ExportInvoice;
import com.motiveschina.erp.application.service.shipment.ExportInvoiceItem;
import com.motiveschina.erp.application.service.shipment.ExportPackingList;
import com.motiveschina.erp.application.service.shipment.ExportPackingListItem;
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

    public ExportInvoice generateExportInvoice(ShipmentOrder shipmentOrder) {
        List<MaterialShipment> shipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportInvoice invoice = new ExportInvoice();
        invoice.setShipmentOrderId(shipmentOrder.getId());
        invoice.setInvoiceNo(shipmentOrder.getInvoiceNo());
        invoice.setInvoiceDate(shipmentOrder.getDeliveryDate() != null ? shipmentOrder.getDeliveryDate() : LocalDate.now());

        if (shipmentOrder.getCompany() != null) {
            invoice.setSellerName(shipmentOrder.getCompany().getName());
            invoice.setSellerAddress(shipmentOrder.getCompany().getAddress());
            invoice.setBankerName(shipmentOrder.getCompany().getBankName());
            invoice.setBankerAddress(shipmentOrder.getCompany().getBankAddress());
        }

        invoice.setImporterName(getBuyerName(shipmentOrder));
        invoice.setImporterAddress(getBuyerAddress(shipmentOrder));
        invoice.setImporterTin(getBuyerTin(shipmentOrder));

        if (shipmentOrder.getIncoterms() != null) {
            invoice.setIncoterms(shipmentOrder.getIncoterms().name());
        }
        invoice.setPaymentTerms(shipmentOrder.getPaymentMethod());
        invoice.setCurrency("USD");
        invoice.setRemark(shipmentOrder.getRemark());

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
            String domesticSource = null;
            String composition = null;
            String width = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                descriptionEn = material.getInvoiceNameEn();
                hsCode = material.getHsCode();
                goodsNameCn = material.getInvoiceName();
                unitCn = material.getCustomsUnit();
                unitEn = material.getBaseUnit();
                domesticSource = material.getDomesticSource();
                composition = material.getComposition();
                width = material.getSpecification();
            }

            if (shipment.getStyle() != null && descriptionEn == null) {
                descriptionEn = shipment.getStyle().getStyleName();
            }

            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }
            if (shipment.getInlandOrigin() != null) {
                domesticSource = shipment.getInlandOrigin();
            }

            item.setDescriptionEn(descriptionEn);
            item.setHsCode(hsCode);
            item.setGoodsNameCn(goodsNameCn);
            item.setUnitCn(unitCn);
            item.setUnitEn(unitEn);
            item.setDomesticSource(domesticSource);
            item.setComposition(composition);
            item.setWidth(width);
            item.setOriginCountry("CHINA");

            item.setQuantity(shipment.getExportQuantity());
            item.setUnitPrice(shipment.getCustomsUnitPrice());
            item.setTotalPrice(shipment.getTotalAmount());

            return item;
        }).toList();
    }

    public ExportPackingList generateExportPackingList(ShipmentOrder shipmentOrder) {
        List<MaterialShipment> shipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportPackingList packingList = new ExportPackingList();
        packingList.setShipmentOrderId(shipmentOrder.getId());
        packingList.setPackingListNo(shipmentOrder.getInvoiceNo());
        packingList.setInvoiceNo(shipmentOrder.getInvoiceNo());
        packingList.setInvoiceDate(shipmentOrder.getDeliveryDate() != null ? shipmentOrder.getDeliveryDate() : LocalDate.now());
        packingList.setInvoiceCurrency("USD");

        if (shipmentOrder.getCompany() != null) {
            packingList.setSellerName(shipmentOrder.getCompany().getName());
            packingList.setSellerAddress(shipmentOrder.getCompany().getAddress());
        }

        packingList.setImporterName(getBuyerName(shipmentOrder));
        packingList.setImporterAddress(getBuyerAddress(shipmentOrder));
        packingList.setImporterTin(getBuyerTin(shipmentOrder));

        if (shipmentOrder.getIncoterms() != null) {
            packingList.setIncoterms(shipmentOrder.getIncoterms().name());
        }
        packingList.setPaymentTerms(shipmentOrder.getPaymentMethod());

        packingList.setConsignee(getConsigneeName(shipmentOrder));

        packingList.setTotalNetWeight(calculateTotalNetWeight(shipments));
        packingList.setTotalGrossWeight(calculateTotalGrossWeight(shipments));
        packingList.setTotalPackages(calculateTotalPackages(shipments));
        packingList.setTotalMeasurement(calculateTotalVolume(shipments));

        packingList.setRemark(shipmentOrder.getRemark());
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

    public ExportContract generateExportContract(ShipmentOrder shipmentOrder) {
        List<MaterialShipment> shipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportContract contract = new ExportContract();
        contract.setShipmentOrderId(shipmentOrder.getId());
        contract.setContractNo(shipmentOrder.getInvoiceNo());
        contract.setContractDate(shipmentOrder.getDeliveryDate() != null ? shipmentOrder.getDeliveryDate() : LocalDate.now());

        if (shipmentOrder.getCompany() != null) {
            contract.setSeller(shipmentOrder.getCompany().getName());
        }

        contract.setBuyer(getBuyerName(shipmentOrder));
        contract.setDeliveryDate(shipmentOrder.getDeliveryDate());
        contract.setPaymentTerms(shipmentOrder.getPaymentMethod());
        contract.setTotalAmount(calculateTotalAmount(shipments));
        contract.setRemark(shipmentOrder.getRemark());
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

    public ExportDeclaration generateExportDeclaration(ShipmentOrder shipmentOrder) {
        List<MaterialShipment> shipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
        shipments.sort(Comparator.comparing(MaterialShipment::getItemNo, Comparator.nullsLast(Comparator.naturalOrder())));

        ExportDeclaration declaration = new ExportDeclaration();
        declaration.setShipmentOrderId(shipmentOrder.getId());

        if (shipmentOrder.getNo() != null) {
            declaration.setNo(shipmentOrder.getNo().toString());
            declaration.setCustomsNo(shipmentOrder.getNo().toString());
        }

        if (shipmentOrder.getCompany() != null) {
            declaration.setDomesticSender(shipmentOrder.getCompany().getName());
            declaration.setDomesticSenderCode(shipmentOrder.getCompany().getUnifiedCode());
            declaration.setProductionUnit(shipmentOrder.getCompany().getName());
            declaration.setProductionUnitCode(shipmentOrder.getCompany().getUnifiedCode());
        }

        declaration.setOverseasReceiver(getConsigneeName(shipmentOrder));

        declaration.setExportDate(shipmentOrder.getDeliveryDate());
        declaration.setContractNo(shipmentOrder.getInvoiceNo());
        declaration.setTransportMode(shipmentOrder.getTransportType());

        if (shipmentOrder.getIncoterms() != null) {
            declaration.setDealMode(shipmentOrder.getIncoterms().name());
        }

        declaration.setGrossWeight(calculateTotalGrossWeight(shipments));
        declaration.setNetWeight(calculateTotalNetWeight(shipments));
        declaration.setPackageCount(calculateTotalPackages(shipments));

        declaration.setRemark(shipmentOrder.getRemark());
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
            String domesticSource = null;
            String composition = null;

            if (shipment.getMaterial() != null) {
                var material = shipment.getMaterial();
                hsCode = material.getHsCode();
                goodsName = material.getInvoiceName();
                goodsNameEn = material.getInvoiceNameEn();
                goodsSpec = material.getGdsModelDesc();
                declareUnit = material.getCustomsUnit();
                domesticSource = material.getDomesticSource();
                composition = material.getComposition();
            }

            if (shipment.getHsCode() != null) {
                hsCode = shipment.getHsCode();
            }
            if (shipment.getInlandOrigin() != null) {
                domesticSource = shipment.getInlandOrigin();
            }

            item.setHsCode(hsCode);
            item.setGoodsName(goodsName);
            item.setGoodsNameEn(goodsNameEn);
            item.setGoodsSpec(goodsSpec);
            item.setDeclareUnit(declareUnit);
            item.setDomesticSource(domesticSource);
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

    private String getBuyerName(ShipmentOrder shipmentOrder) {
        if (shipmentOrder.getBuyerType() == null) return null;
        return switch (shipmentOrder.getBuyerType()) {
            case CUSTOMER -> shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getName() : null;
            case COMPANY -> shipmentOrder.getBuyerCompany() != null ? shipmentOrder.getBuyerCompany().getName() : null;
            case FACTORY -> shipmentOrder.getBuyerFactory() != null ? shipmentOrder.getBuyerFactory().getName() : null;
        };
    }

    private String getBuyerAddress(ShipmentOrder shipmentOrder) {
        if (shipmentOrder.getBuyerType() == null) return null;
        return switch (shipmentOrder.getBuyerType()) {
            case CUSTOMER -> shipmentOrder.getBuyerCustomer() != null ? shipmentOrder.getBuyerCustomer().getAddress() : null;
            case COMPANY -> shipmentOrder.getBuyerCompany() != null ? shipmentOrder.getBuyerCompany().getAddress() : null;
            case FACTORY -> shipmentOrder.getBuyerFactory() != null ? shipmentOrder.getBuyerFactory().getAddress() : null;
        };
    }

    private String getBuyerTin(ShipmentOrder shipmentOrder) {
        if (shipmentOrder.getBuyerType() == null) return null;
        return switch (shipmentOrder.getBuyerType()) {
            case CUSTOMER -> null;
            case COMPANY -> shipmentOrder.getBuyerCompany() != null ? shipmentOrder.getBuyerCompany().getUnifiedCode() : null;
            case FACTORY -> shipmentOrder.getBuyerFactory() != null ? shipmentOrder.getBuyerFactory().getTaxNumber() : null;
        };
    }

    private String getConsigneeName(ShipmentOrder shipmentOrder) {
        if (shipmentOrder.getConsigneeType() == null) return null;
        return switch (shipmentOrder.getConsigneeType()) {
            case CUSTOMER -> shipmentOrder.getConsigneeCustomer() != null ? shipmentOrder.getConsigneeCustomer().getName() : null;
            case FACTORY -> shipmentOrder.getConsigneeFactory() != null ? shipmentOrder.getConsigneeFactory().getName() : null;
        };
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

    public Workbook generateExportExcel(ShipmentOrder shipmentOrder) throws IOException {
        ClassPathResource templateResource = new ClassPathResource("templates/shipment/MaterialExport.tpl.xlsx");
        InputStream templateStream = templateResource.getInputStream();
        TemplateExportParams params = new TemplateExportParams(templateStream);

        Map<String, Object> data = new HashMap<>();

        ExportInvoice invoice = generateExportInvoice(shipmentOrder);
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

        ExportPackingList packingList = generateExportPackingList(shipmentOrder);
        data.put("packingListNo", packingList.getPackingListNo());
        data.put("totalNetWeight", packingList.getTotalNetWeight());
        data.put("totalGrossWeight", packingList.getTotalGrossWeight());
        data.put("totalPackages", packingList.getTotalPackages());
        data.put("totalMeasurement", packingList.getTotalMeasurement());
        data.put("consignee", packingList.getConsignee());
        data.put("packingItems", packingList.getItems());

        ExportContract contract = generateExportContract(shipmentOrder);
        data.put("contractNo", contract.getContractNo());
        data.put("contractDate", contract.getContractDate());
        data.put("seller", contract.getSeller());
        data.put("buyer", contract.getBuyer());
        data.put("deliveryDate", contract.getDeliveryDate());
        data.put("contractTotalAmount", contract.getTotalAmount());
        data.put("contractItems", contract.getItems());

        ExportDeclaration declaration = generateExportDeclaration(shipmentOrder);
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