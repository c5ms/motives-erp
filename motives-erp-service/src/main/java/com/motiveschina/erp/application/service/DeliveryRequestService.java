package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseScheduleConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseShipmentConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.purchase.*;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final MaterialPurchaseShipmentConverter materialPurchaseShipmentConverter;
    private final MaterialPurchaseScheduleConverter materialPurchaseScheduleConverter;

    @Transactional(readOnly = true)
    public Page<DeliveryRequestDto> query(DeliveryRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(DeliveryRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                Subquery<Long> sq = q.subquery(Long.class);
                var bsRoot = sq.from(BulkShipment.class);
                sq.select(bsRoot.get("id"));
                sq.where(b.equal(bsRoot.get(BulkShipment.Fields.deliveryRequestId), root.get("id")),
                    b.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + query.getInvoiceNo() + "%"));
                return b.exists(sq);
            })
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getPortOfLoading()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfLoading), query.getPortOfLoading()))
            .and(StringUtils.isNotBlank(query.getPortOfDestination()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfDestination), query.getPortOfDestination()))
            .and(Objects.nonNull(query.getShipDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateFrom()))
            .and(Objects.nonNull(query.getShipDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateTo()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getTradeMode()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.tradeMode), query.getTradeMode()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = q.subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("deliveryRequestId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));

                var subMat = q.subquery(Long.class);
                var rootMat = subMat.from(com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment.class);
                subMat.select(rootMat.get("id"));
                subMat.where(b.equal(rootMat.get("deliveryRequestId"), root.get("id")),
                    b.like(rootMat.get("purchaseSchedule").get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));

                return b.or(b.exists(subBulk), b.exists(subMat));
            })
            .getSpec();
        var page = deliveryRequestRepository.findAll(spec, pageable);
        return page.map(deliveryRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto save(DeliveryRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(deliveryRequestRepository::require)
            .orElseGet(DeliveryRequest::new);

        if (request.isNew()) {
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
            request.setCustomer(customerRepository.require(dto.getCustomerId()));
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_REQUEST));
            request.setGoodType(dto.getDeliveryType());
            request.setTradeMode(dto.getTradeMode() != null ? dto.getTradeMode() : DeliveryTradeMode.EXPORT);
            request.setStatus(DeliveryRequestStatus.DRAFT);
        } else {
            AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改");
            AssertionUtils.must(dto.getTransportType() != null, "运输方式必填");
        }

        request.setShipDate(dto.getShipDate());
        request.setPortOfLoading(dto.getPortOfLoading());
        request.setPortOfDestination(dto.getPortOfDestination());
        request.setShipper(dto.getShipper());
        request.setConsignee(dto.getConsignee());
        request.setNotifier(dto.getNotifier());
        request.setLoadingContact(dto.getLoadingContact());
        request.setTotalGrossWeight(dto.getTotalGrossWeight());
        request.setTotalNetWeight(dto.getTotalNetWeight());
        request.setTotalCarton(dto.getTotalCarton());
        request.setTotalVolume(dto.getTotalVolume());
        request.setTransportType(dto.getTransportType());
        request.setContainerType(dto.getContainerType());
        request.setContainerQuantity(dto.getContainerQuantity());
        request.setPackingDescription(dto.getPackingDescription());
        request.setPackingSequence(dto.getPackingSequence());
        request.setContainerMode(dto.getContainerMode());
        request.setPrePackingNo(dto.getPrePackingNo());
        request.setActualPackingNo(dto.getActualPackingNo());
        request.setRemark(dto.getRemark());
        request.setTradeMode(dto.getTradeMode());
        // 走货发票号：仅物料类型允许手工维护，大货保持来自走货计划的汇总
        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {
            request.setInvoiceNo(dto.getInvoiceNo());
        }
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto submit(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        request.submit();
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.canDelete(), "仅草稿可删除");
        var shipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        for (var bulkShipment : shipments) {
            bulkShipment.cancelDelivery();
            bulkShipmentRepository.save(bulkShipment);
        }
        materialPurchaseShipmentRepository.deleteAll(materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId));
        deliveryRequestRepository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto revoke(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        request.revoke();
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto addBulks(Long requestId, List<Long> bulkShipmentIds) {
        var request = deliveryRequestRepository.require(requestId);
        var requiredIncoterms = getRequiredIncotermsForRequest(requestId);
        var requiredCompanyId = getRequiredCompanyIdForRequest(requestId);
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);

        // 批量选择校验：所选走货计划内部也必须一致
        validateCompanyConsistencyForBulkSelection(requiredCompanyId, bulkShipments);
        validateIncotermsConsistencyForBulkSelection(requiredIncoterms, bulkShipments);

        for (var ship : bulkShipments) {
            AssertionUtils.must(ship.getDeliveryRequestId() == null, "只能选择未提出运委托的走货计划");
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), ship.getIncoterms())) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选走货计划价格条款为：" + (ship.getIncoterms() != null ? ship.getIncoterms() : "未填"));
            }
            var companyId = resolveCompanyId(ship);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选走货计划往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            ship.requestDelivery(requestId);
            bulkShipmentRepository.save(ship);
        }
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeBulk(Long requestId, Long bulkShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.cancelDelivery();
        bulkShipmentRepository.save(bulkShipment);
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulks(Long requestId) {
        return bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableBulkShipments(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        return bulkShipmentRepository.findAvailableBulkShipmentsForDeliveryRequest(request.getCustomer().getId()).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryRequestDto> getById(Long id) {
        return deliveryRequestRepository.findById(id).map(deliveryRequestConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateActualPackingNo(Long requestId, String actualPackingNo) {
        var request = deliveryRequestRepository.require(requestId);
        request.setActualPackingNo(actualPackingNo);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    /** 本委托下已有走货/采购物料出运的价格条款（一致时返回唯一值，无或空则 empty） */
    private Optional<String> getRequiredIncotermsForRequest(Long requestId) {
        var bulkIncoterms = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var materialIncoterms = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(MaterialPurchaseShipment::getIncoterms).filter(StringUtils::isNotBlank);
        var distinct = Stream.concat(bulkIncoterms, materialIncoterms).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划与采购物料出运的价格条款必须一致，当前存在多种：" + String.join("、", distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    /** 本委托下已有走货/采购物料出运的往来账户（公司抬头）ID（一致时返回唯一值；多值直接抛错） */
    private Optional<Long> getRequiredCompanyIdForRequest(Long requestId) {
        var bulkCompanyIds = bulkShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var materialCompanyIds = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(this::resolveCompanyId)
            .filter(Objects::nonNull);
        var distinct = Stream.concat(bulkCompanyIds, materialCompanyIds).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "出运委托中走货计划与采购物料出运的往来账户必须一致，当前存在多个公司抬头：" + companyNames(distinct));
        }
        return distinct.isEmpty() ? Optional.empty() : Optional.of(distinct.get(0));
    }

    private Long resolveCompanyId(BulkShipment ship) {
        if (ship == null) return null;
        var schedule = ship.getProductionSchedule();
        var contract = schedule != null ? schedule.getContract() : null;
        var company = contract != null ? contract.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private Long resolveCompanyId(MaterialPurchaseSchedule schedule) {
        if (schedule == null) return null;
        var contract = schedule.getContract();
        var company = contract != null ? contract.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private Long resolveCompanyId(MaterialPurchaseShipment shipment) {
        if (shipment == null) return null;
        var contract = shipment.getContract();
        var company = contract != null ? contract.getCompany() : null;
        return company != null ? company.getId() : null;
    }

    private void validateCompanyConsistencyForBulkSelection(Optional<Long> requiredCompanyId, List<BulkShipment> selections) {
        var distinct = selections.stream().map(this::resolveCompanyId).filter(Objects::nonNull).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的走货计划涉及多个往来账户（公司抬头不一致），请先拆分选择：" + companyNames(distinct));
        }
        if (requiredCompanyId.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredCompanyId.get(), distinct.get(0))) {
            AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），本次选择为：" + companyNames(distinct));
        }
    }

    private void validateCompanyConsistencyForScheduleSelection(Optional<Long> requiredCompanyId, List<MaterialPurchaseSchedule> selections) {
        var distinct = selections.stream().map(this::resolveCompanyId).filter(Objects::nonNull).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的采购计划涉及多个往来账户（公司抬头不一致），请先拆分选择：" + companyNames(distinct));
        }
        if (requiredCompanyId.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredCompanyId.get(), distinct.get(0))) {
            AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），本次选择为：" + companyNames(distinct));
        }
    }

    private void validateIncotermsConsistencyForBulkSelection(Optional<String> requiredIncoterms, List<BulkShipment> selections) {
        var distinct = selections.stream().map(BulkShipment::getIncoterms).filter(StringUtils::isNotBlank).distinct().toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的走货计划存在多种价格条款，请先拆分选择：" + String.join("、", distinct));
        }
        if (requiredIncoterms.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredIncoterms.get(), distinct.get(0))) {
            AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），本次选择为：" + String.join("、", distinct));
        }
    }

    private void validateIncotermsConsistencyForScheduleSelection(Optional<String> requiredIncoterms, List<MaterialPurchaseSchedule> selections) {
        var distinct = selections.stream()
            .map(s -> s.getContract() != null ? s.getContract().getIncoterms() : null)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .toList();
        if (distinct.size() > 1) {
            AssertionUtils.must(false, "本次选择的采购计划存在多种价格条款，请先拆分选择：" + String.join("、", distinct));
        }
        if (requiredIncoterms.isPresent() && !distinct.isEmpty() && !Objects.equals(requiredIncoterms.get(), distinct.get(0))) {
            AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），本次选择为：" + String.join("、", distinct));
        }
    }

    private String companyName(Long companyId) {
        if (companyId == null) return null;
        var c = companyRepository.require(companyId);
        return c.getName() != null ? c.getName() : String.valueOf(companyId);
    }

    private String companyNames(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) return "";
        var ids = companyIds.stream().filter(Objects::nonNull).distinct().toList();
        var map = companyRepository.findAllById(ids).stream()
            .collect(Collectors.toMap(Company::getId, c -> c.getName() != null ? c.getName() : String.valueOf(c.getId()), (a, b) -> a));
        return ids.stream().map(id -> map.getOrDefault(id, String.valueOf(id))).collect(Collectors.joining("、"));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto addMaterials(Long requestId, List<Long> purchaseScheduleIds) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可添加物料");
        AssertionUtils.must(request.getGoodType() == DeliveryGoodType.MATERIAL, "仅物料类型委托可添加采购物料");
        var requiredIncoterms = getRequiredIncotermsForRequest(requestId);
        var requiredCompanyId = getRequiredCompanyIdForRequest(requestId);
        var schedules = materialPurchaseScheduleRepository.findAllById(purchaseScheduleIds);

        // 批量选择校验：所选采购计划内部也必须一致
        validateCompanyConsistencyForScheduleSelection(requiredCompanyId, schedules);
        validateIncotermsConsistencyForScheduleSelection(requiredIncoterms, schedules);

        for (var schedule : schedules) {
            var contractIncoterms = schedule.getContract() != null ? schedule.getContract().getIncoterms() : null;
            if (requiredIncoterms.isPresent() && !Objects.equals(requiredIncoterms.get(), contractIncoterms)) {
                AssertionUtils.must(false, "价格条款必须与本委托已有走货计划/采购物料出运一致（当前为 " + requiredIncoterms.get() + "），所选采购计划合同价格条款为：" + (contractIncoterms != null ? contractIncoterms : "未填"));
            }
            var companyId = resolveCompanyId(schedule);
            if (requiredCompanyId.isPresent() && !Objects.equals(requiredCompanyId.get(), companyId)) {
                AssertionUtils.must(false, "往来账户必须与本委托已有走货计划/采购物料出运一致（当前为 " + companyName(requiredCompanyId.get()) + "），所选采购计划往来账户为：" + (companyId != null ? companyName(companyId) : "未填"));
            }
            AssertionUtils.must(!materialPurchaseShipmentRepository.existsByDeliveryRequestIdAndPurchaseScheduleId(requestId, schedule.getId()), "采购计划已加入本委托");
            var shipment = new MaterialPurchaseShipment();
            shipment.setDeliveryRequestId(requestId);
            shipment.setPurchaseSchedule(schedule);
            shipment.setContract(schedule.getContract());
            shipment.setIncoterms(schedule.getContract() != null ? schedule.getContract().getIncoterms() : null);
            shipment.setBulkOrderId(schedule.getBulkOrder() != null ? schedule.getBulkOrder().getId() : null);
            shipment.setCustomer(schedule.getCustomer());
            shipment.setStyle(schedule.getStyle());
            shipment.setMaterial(schedule.getMaterial());
            shipment.setSupplier(schedule.getSupplier());
            shipment.setWarehouseNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_SHIPMENT));
            shipment.setShipQuantity(schedule.getPurchaseQuantity());
            // 大货物料：用关联订单排产的加贸手册；备料：用采购单计划加贸手册；项号默认空
            if (schedule.getBulkOrder() != null) {
                var ps = productionScheduleRepository.findByBulkOrderId(schedule.getBulkOrder().getId()).orElse(null);
                shipment.setEmlHead(ps != null ? ps.getEmlHead() : null);
                shipment.setEmlItemNo(null);
            } else if (schedule.getPurchaseOrder() != null) {
                var order = schedule.getPurchaseOrder();
                shipment.setEmlHead(order.getPlanEmlHead());
                shipment.setEmlItemNo(null);
            }
            shipment.tidy();
            materialPurchaseShipmentRepository.save(shipment);
        }
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto removeMaterial(Long requestId, Long materialPurchaseShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");
        materialPurchaseShipmentRepository.delete(shipment);
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseShipmentDto> listMaterials(Long requestId) {
        return materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(materialPurchaseShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseScheduleDto> listAvailableMaterialSchedules(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        // 已加入本委托的采购计划 ID，不再在可选项中展示
        Set<Long> alreadyAddedScheduleIds = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId).stream()
            .map(MaterialPurchaseShipment::getPurchaseSchedule)
            .filter(Objects::nonNull)
            .map(MaterialPurchaseSchedule::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var spec = Specifications.query(MaterialPurchaseSchedule.class)
            .and((root, query, criteriaBuilder) -> {
                if (query.getResultType() == MaterialPurchaseSchedule.class) {
                    root.fetch("material", JoinType.LEFT);
                    root.fetch("supplier", JoinType.LEFT);
                    root.fetch("contract", JoinType.LEFT);
                    query.distinct(true);
                }
                return criteriaBuilder.conjunction();
            })
            .and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE))
            .and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("customer").get("id"), request.getCustomer().getId()))
            .and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("isShipped"), false))
            .and(!alreadyAddedScheduleIds.isEmpty(), (root, query, criteriaBuilder) -> criteriaBuilder.not(root.get("id").in(alreadyAddedScheduleIds)))
            .getSpec();
        return materialPurchaseScheduleRepository.findAll(spec)
            .stream()
            .map(materialPurchaseScheduleConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateMaterialShipment(Long requestId, List<MaterialPurchaseShipmentDto> list) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改出运数量");
        if (list != null) {
            for (var dto : list) {
                if (dto.getId() == null) continue;
                var shipment = materialPurchaseShipmentRepository.require(dto.getId());
                AssertionUtils.must(Objects.equals(shipment.getDeliveryRequestId(), requestId), "该物料出运不属于本委托");
                var qty = dto.getShipQuantity() != null ? dto.getShipQuantity() : java.math.BigDecimal.ZERO;
                AssertionUtils.must(qty.compareTo(java.math.BigDecimal.ZERO) >= 0, "出运数量不能为负");
                shipment.setHsCode(dto.getHsCode());
                shipment.setSupplierCustoms(Boolean.TRUE.equals(dto.getSupplierCustoms()));
                shipment.setBrand(dto.getBrand());
                shipment.setInlandOrigin(dto.getInlandOrigin());
                shipment.setItemNo(dto.getItemNo());
                shipment.setShipQuantity(qty);
                shipment.setTotalGrossWeight(dto.getTotalGrossWeight());
                shipment.setTotalNetWeight(dto.getTotalNetWeight());
                shipment.setTotalVolume(dto.getTotalVolume());
                shipment.tidy();
                materialPurchaseShipmentRepository.save(shipment);
            }
        }
        var materialShipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(requestId);
        request.updateFromMaterialShipments(materialShipments);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequestDto updateBulkShipments(Long requestId, List<BulkShipmentDto> list) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改走货计划");
        if (list != null) {
            var dtoMap = list.stream()
                .filter(Objects::nonNull)
                .filter(dto -> dto.getId() != null)
                .collect(Collectors.toMap(BulkShipmentDto::getId, Function.identity(), (a, b) -> b));
            if (!dtoMap.isEmpty()) {
                var bulkShipments = bulkShipmentRepository.findAllById(dtoMap.keySet());
                for (BulkShipment bulkShipment : bulkShipments) {
                    AssertionUtils.must(Objects.equals(bulkShipment.getDeliveryRequestId(), requestId), "该走货计划不属于本委托");
                    var dto = dtoMap.get(bulkShipment.getId());
                    if (dto == null) continue;
                    bulkShipment.setBrand(dto.getBrand());
                    bulkShipment.setInlandOrigin(dto.getInlandOrigin());
                    bulkShipment.setItemNo(dto.getItemNo());
                }
                bulkShipmentRepository.saveAll(bulkShipments);
            }
        }
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return deliveryRequestConverter.toDto(deliveryRequestRepository.save(request));
    }
}
