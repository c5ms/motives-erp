package com.motiveschina.erp.application.service;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.common.SinosureExportStyleHandler;
import com.motiveschina.erp.application.converter.SinosureConverter;
import com.motiveschina.erp.application.converter.SinosureBulkShipmentConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.SinosureManager;
import com.motiveschina.erp.application.model.command.SinosureCommand;
import com.motiveschina.erp.application.model.dto.SinosureDto;
import com.motiveschina.erp.application.model.dto.SinosureBulkShipmentDto;
import com.motiveschina.erp.application.model.query.SinosureQuery;
import com.motiveschina.erp.application.model.vo.SinosureBulkShipmentExportVo;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import com.motiveschina.erp.domain.shipment.sinosure.SinosureRepository;
import com.motiveschina.erp.domain.shipment.sinosure.SinosureStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.web.Download;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 出口险单据服务
 * 定位：应用层业务用例
 */
@Service
@RequiredArgsConstructor
public class SinosureService {

    private final SinosureRepository sinosureRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final SinosureConverter sinosureConverter;
    private final SinosureBulkShipmentConverter sinosureBulkShipmentConverter;
    private final SinosureManager sinosureManager;

    @Transactional(readOnly = true)
    public Page<SinosureDto> query(SinosureQuery query, Pageable pageable) {
        var spec = Specifications.query(Sinosure.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(Sinosure.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getPolicyNo()), (root, q, b) -> b.like(root.get(Sinosure.Fields.policyNo), "%" + query.getPolicyNo() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(Sinosure.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getDepartureDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(Sinosure.Fields.departureDateFrom), query.getDepartureDateFrom()))
            .and(Objects.nonNull(query.getDepartureDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(Sinosure.Fields.departureDateTo), query.getDepartureDateTo()))
            .and(Objects.nonNull(query.getDepartureDateFromFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(Sinosure.Fields.departureDateFrom), query.getDepartureDateFromFrom()))
            .and(Objects.nonNull(query.getDepartureDateFromTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(Sinosure.Fields.departureDateFrom), query.getDepartureDateFromTo()))
            .getSpec();
        var page = sinosureRepository.findAll(spec, pageable);
        return page.map(sinosureConverter::toQueryResult);
    }

    @Transactional(readOnly = true)
    public SinosureDto getById(Long id) {
        var sinosure = sinosureRepository.require(id);
        return sinosureConverter.toDto(sinosure);
    }

    @Transactional(rollbackFor = Exception.class)
    public SinosureDto save(SinosureCommand command) {
        var sinosure = Optional.ofNullable(command.getId())
            .map(sinosureRepository::require)
            .orElseGet(Sinosure::new);

        if (sinosure.isNew()) {
            sinosure.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SINOSURE));
            sinosure.setStatus(SinosureStatus.DRAFT);
        } else {
            AssertionUtils.must(sinosure.canEdit(), "只有草稿可编辑");
        }

        sinosure.setPolicyNo(command.getPolicyNo());
        sinosure.setDepartureDateFrom(command.getDepartureDateFrom());
        sinosure.setDepartureDateTo(command.getDepartureDateTo());

        var saved = sinosureRepository.save(sinosure);
        return sinosureConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var sinosure = sinosureRepository.require(id);
        AssertionUtils.must(sinosure.canDelete(), "只有草稿可删除");

        unlinkBulkShipments(id);

        sinosureRepository.delete(sinosure);
    }

    @Transactional(rollbackFor = Exception.class)
    public SinosureDto effective(Long id) {
        var sinosure = sinosureRepository.require(id);
        sinosure.effective();
        var saved = sinosureRepository.save(sinosure);
        return sinosureConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public SinosureDto revoke(Long id) {
        var sinosure = sinosureRepository.require(id);
        sinosure.revoke();
        var saved = sinosureRepository.save(sinosure);
        return sinosureConverter.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<SinosureBulkShipmentDto> listAvailableBulkShipments(Long sinosureId) {
        var sinosure = sinosureRepository.require(sinosureId);
        var availableShipments = sinosureManager.findAvailableBulkShipments(sinosure);
        return availableShipments.stream()
            .map(sinosureBulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<SinosureBulkShipmentDto> listLinkedBulkShipments(Long sinosureId) {
        var sinosure = sinosureRepository.require(sinosureId);
        var allShipments = bulkShipmentRepository.findAll();
        var linkedShipments = allShipments.stream()
            .filter(shipment -> shipment.getSinosure() != null && Objects.equals(shipment.getSinosure().getId(), sinosureId))
            .toList();
        return linkedShipments.stream()
            .map(sinosureBulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void linkBulkShipments(Long sinosureId, List<Long> bulkShipmentIds) {
        var sinosure = sinosureRepository.require(sinosureId);
        AssertionUtils.must(sinosure.canEdit(), "只有草稿可关联成衣走货计划");

        CollectionUtil.emptyIfNull(bulkShipmentIds).forEach(shipmentId -> {
            var shipment = bulkShipmentRepository.require(shipmentId);
            shipment.setSinosure(sinosure);
            bulkShipmentRepository.save(shipment);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlinkBulkShipments(Long sinosureId, List<Long> bulkShipmentIds) {
        var sinosure = sinosureRepository.require(sinosureId);
        AssertionUtils.must(sinosure.canEdit(), "只有草稿可取消关联成衣走货计划");

        CollectionUtil.emptyIfNull(bulkShipmentIds).forEach(shipmentId -> {
            var shipment = bulkShipmentRepository.require(shipmentId);
            AssertionUtils.must(shipment.getSinosure() != null && Objects.equals(shipment.getSinosure().getId(), sinosureId), "成衣走货计划未关联当前出口险单据");
            shipment.setSinosure(null);
            bulkShipmentRepository.save(shipment);
        });
    }

    private void unlinkBulkShipments(Long sinosureId) {
        var allShipments = bulkShipmentRepository.findAll();
        var linkedShipments = allShipments.stream()
            .filter(shipment -> shipment.getSinosure() != null && Objects.equals(shipment.getSinosure().getId(), sinosureId))
            .toList();
        linkedShipments.forEach(shipment -> {
            shipment.setSinosure(null);
            bulkShipmentRepository.save(shipment);
        });
    }

    @Transactional(readOnly = true)
    public Download exportBulkShipments(Long sinosureId) throws Exception {
        var sinosure = sinosureRepository.require(sinosureId);
        var allShipments = bulkShipmentRepository.findAll();
        var linkedShipments = allShipments.stream()
            .filter(shipment -> shipment.getSinosure() != null && Objects.equals(shipment.getSinosure().getId(), sinosureId))
            .toList();

        var seqNo = new AtomicInteger(1);
        var exportList = new ArrayList<>(linkedShipments.stream()
            .map(shipment -> sinosureBulkShipmentConverter.toExportVo(shipment, seqNo.getAndIncrement()))
            .toList());

        ExportParams exportParams = new ExportParams("出口险投保清单", "出口险投保清单");
        exportParams.setStyle(SinosureExportStyleHandler.class);

        Workbook workbook = ExcelExportUtil.exportExcel(exportParams, SinosureBulkShipmentExportVo.class, exportList);
        
        // 给所有单元格添加边框
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            for (int rowNum = 0; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row != null) {
                    for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                        Cell cell = row.getCell(cellNum);
                        if (cell != null) {
                            CellStyle style = cell.getCellStyle();
                            if (style == null) {
                                style = workbook.createCellStyle();
                            }
                            style.setBorderTop(BorderStyle.THIN);
                            style.setBorderBottom(BorderStyle.THIN);
                            style.setBorderLeft(BorderStyle.THIN);
                            style.setBorderRight(BorderStyle.THIN);
                            style.setTopBorderColor(IndexedColors.BLACK.getIndex());
                            style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
                            style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
                            style.setRightBorderColor(IndexedColors.BLACK.getIndex());
                            cell.setCellStyle(style);
                        }
                    }
                }
            }
        }

        var outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        var filename = "出口险投保清单_" + (sinosure.getNo() != null ? sinosure.getNo().toString() : sinosureId) + ".xlsx";
        return Download.of(filename, outputStream::writeTo);
    }
}