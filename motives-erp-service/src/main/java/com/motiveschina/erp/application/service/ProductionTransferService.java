package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionTransferConverter;
import com.motiveschina.erp.application.model.dto.ProductionTransferDto;
import com.motiveschina.erp.application.model.query.ProductionTransferQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.production.transfer.ProductionTransfer;
import com.motiveschina.erp.domain.production.transfer.ProductionTransferMode;
import com.motiveschina.erp.domain.production.transfer.ProductionTransferRepository;
import com.motiveschina.erp.domain.production.transfer.ProductionTransferStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionTransferService {

    private final ProductionTransferRepository productionTransferRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final FactoryRepository factoryRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ProductionTransferConverter productionTransferConverter;
    private final BulkShipmentRepository bulkShipmentRepository;

    @Transactional(readOnly = true)
    public Optional<ProductionTransferDto> getById(Long id) {
        return productionTransferRepository.findById(id).map(productionTransferConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ProductionTransferDto> query(ProductionTransferQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionTransfer.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(ProductionTransfer.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(ProductionTransfer.Fields.status), query.getStatus()))
            .and(query.getFromScheduleId() != null, (root, q, b) -> b.equal(root.get(ProductionTransfer.Fields.fromSchedule).get("id"), query.getFromScheduleId()))
            .getSpec();
        return productionTransferRepository.findAll(spec, pageable).map(productionTransferConverter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionTransferDto save(ProductionTransferDto dto) {
        AssertionUtils.must(dto.getFromScheduleId() != null, "原排产不能为空");
        var transfer = Optional.ofNullable(dto.getId())
            .map(productionTransferRepository::require)
            .orElseGet(ProductionTransfer::new);

        if (!transfer.isNew()) {
            AssertionUtils.must(transfer.getStatus() == ProductionTransferStatus.DRAFT || transfer.getStatus() == ProductionTransferStatus.REVOKED, "仅草稿或已撤销可保存修改");
        }

        if (transfer.isNew()) {
            transfer.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PRODUCTION_TRANSFER));
            transfer.setStatus(ProductionTransferStatus.DRAFT);
        }

        var schedule = productionScheduleRepository.require(dto.getFromScheduleId(), "原排产不存在");
        transfer.setFromSchedule(schedule);
        transfer.setBulkOrder(schedule.getBulkOrder());
        transfer.setCustomer(schedule.getCustomer());
        transfer.setStyle(schedule.getStyle());
        transfer.setFromFactory(schedule.getFactory());

        transfer.setToFactory(dto.getToFactoryId() != null ? factoryRepository.require(dto.getToFactoryId()) : null);
        AssertionUtils.must(dto.getTransferMode() != null, "请选择调厂模式");
        AssertionUtils.must(dto.getDeliveryDate() != null, "请填写新工厂交期");
        transfer.setTransferMode(dto.getTransferMode());
        transfer.setTransferReason(dto.getTransferReason());
        transfer.setDeliveryDate(dto.getDeliveryDate());
        transfer.setUnitPrice(dto.getUnitPrice());
        transfer.setCurrency(dto.getCurrency());
        transfer.setEmlHead(dto.getEmlHeadId() != null ? sasNptsEmlHeadRepository.require(dto.getEmlHeadId()) : null);
        transfer.setExtraTransferAmount(dto.getExtraTransferAmount() != null ? dto.getExtraTransferAmount() : BigDecimal.ZERO);

        return productionTransferConverter.toDto(productionTransferRepository.save(transfer));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionTransferDto submit(Long id) {
        var transfer = productionTransferRepository.require(id, "调厂申请不存在");
        AssertionUtils.must(transfer.getStatus() == ProductionTransferStatus.DRAFT || transfer.getStatus() == ProductionTransferStatus.REVOKED, "只有草稿或已撤销可提交");
        AssertionUtils.must(transfer.getFromSchedule() != null, "请选择原排产");
        AssertionUtils.must(transfer.getToFactory() != null, "请选择目标工厂");
        AssertionUtils.must(transfer.getTransferMode() != null, "请选择调厂模式");
        AssertionUtils.must(StringUtils.isNotBlank(transfer.getTransferReason()), "请填写调厂原因");
        AssertionUtils.must(transfer.getDeliveryDate() != null, "请填写新工厂交期");
        AssertionUtils.must(transfer.getUnitPrice() != null, "请填写新加工单价");

        var fromSchedule = transfer.getFromSchedule();

        if (transfer.getTransferMode() == ProductionTransferMode.FULL) {
            var hasReports = productionReportRepository.existsByScheduleId(fromSchedule.getId());
            AssertionUtils.must(!hasReports, "已有生产记录，不可全部调厂，可以考虑部分调厂");

            var hasShipment = bulkShipmentRepository.existsByProductionScheduleId(fromSchedule.getId());
            AssertionUtils.must(!hasShipment, "已有走货计划，请先取消后调厂");

            fromSchedule.setStatus(ProductionScheduleStatus.TRANSFERRED);
            fromSchedule.tidy();
            productionScheduleRepository.save(fromSchedule);

            var newSchedule = ProductionSchedule.create(fromSchedule.getBulkOrder());
            newSchedule.setFactory(transfer.getToFactory());
            newSchedule.setDeliveryDate(transfer.getDeliveryDate());
            newSchedule.setUnitPrice(transfer.getUnitPrice());
            newSchedule.setCurrency(transfer.getCurrency());
            newSchedule.setEmlHead(transfer.getEmlHead());
            productionScheduleRepository.save(newSchedule);

            var bulkOrder = newSchedule.getBulkOrder();

            transfer.setToSchedule(newSchedule);
        }

        transfer.setStatus(ProductionTransferStatus.EFFECTIVE);
        productionTransferRepository.save(transfer);
        return productionTransferConverter.toDto(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionTransferDto revoke(Long id) {
        var transfer = productionTransferRepository.require(id, "调厂申请不存在");
        AssertionUtils.must(transfer.getStatus() == ProductionTransferStatus.EFFECTIVE, "只有已生效可撤销");

        if (transfer.getTransferMode() == ProductionTransferMode.FULL) {
            var toSchedule = transfer.getToSchedule();
            var fromSchedule = transfer.getFromSchedule();

            var productionReports = productionReportRepository.findByScheduleId(toSchedule.getId());
            AssertionUtils.must(productionReports.isEmpty(), "新排产已有生产数据，不可撤销");
            AssertionUtils.must(toSchedule.getContract() == null, "新排产已关联合同，不可撤销");

            productionScheduleRepository.delete(toSchedule);

            fromSchedule.setStatus(ProductionScheduleStatus.CONTRACT_EFFECTIVE);
            fromSchedule.tidy();
            productionScheduleRepository.save(fromSchedule);
        }

        transfer.setToSchedule(null);
        transfer.setStatus(ProductionTransferStatus.REVOKED);
        return productionTransferConverter.toDto(productionTransferRepository.save(transfer));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var transfer = productionTransferRepository.require(id, "调厂申请不存在");
        AssertionUtils.must(transfer.getStatus() == ProductionTransferStatus.DRAFT || transfer.getStatus() == ProductionTransferStatus.REVOKED, "仅草稿或已撤销可删除");
        productionTransferRepository.delete(transfer);
    }
}
