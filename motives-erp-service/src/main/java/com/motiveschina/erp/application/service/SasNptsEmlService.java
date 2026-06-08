package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.converter.SasNptsEmlConverter;
import com.motiveschina.erp.application.converter.SysFileConverter;
import com.motiveschina.erp.application.manager.CustomsManager;
import com.motiveschina.erp.application.model.dto.AvailableEmlImgDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.SasNptsEmlHeadDto;
import com.motiveschina.erp.application.model.dto.SasNptsEmlImportResult;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.query.SasNptsEmlQuery;
import com.motiveschina.erp.application.service.support.SasNptsEmlImportSupport;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.*;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 加贸手册管理服务
 * 定位：应用层业务用例
 */
@Service
@RequiredArgsConstructor
public class SasNptsEmlService {

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final SasNptsEmlImgRepository sasNptsEmlImgRepository;
    private final SasNptsEmlConverter sasNptsEmlConverter;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final CustomsManager customsManager;
    private final FactoryRepository factoryRepository;
    private final SasNptsEmlImportSupport importSupport;
    private final SysFileConverter sysFileConverter;

    @Transactional(readOnly = true)
    public Page<SasNptsEmlHeadDto> query(SasNptsEmlQuery query, Pageable pageable) {
        var spec = Specifications.query(SasNptsEmlHead.class)
            .and(StringUtils.isNotBlank(query.getSeqNo()), (root, q, cb) -> cb.like(root.get(SasNptsEmlHead.Fields.seqNo), "%" + query.getSeqNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getEmlNo()), (root, q, cb) -> cb.like(root.get(SasNptsEmlHead.Fields.emlNo), "%" + query.getEmlNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBizopEtpsNm()), (root, q, cb) -> cb.like(root.get(SasNptsEmlHead.Fields.bizopEtpsNm), "%" + query.getBizopEtpsNm().trim() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, cb) -> cb.equal(root.get(SasNptsEmlHead.Fields.status), query.getStatus()))
            .getSpec();
        return sasNptsEmlHeadRepository.findAll(spec, pageable).map(sasNptsEmlConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SasNptsEmlHeadDto> search(String keyword, Pageable pageable) {
        if (StringUtils.isBlank(keyword)) {
            return Page.empty(pageable);
        }
        var spec = Specifications.query(SasNptsEmlHead.class)
            .and((root, q, cb) -> cb.or(
                cb.like(root.get(SasNptsEmlHead.Fields.emlNo), "%" + keyword.trim() + "%"),
                cb.like(root.get(SasNptsEmlHead.Fields.bizopEtpsNm), "%" + keyword.trim() + "%"),
                cb.like(root.get(SasNptsEmlHead.Fields.seqNo), "%" + keyword.trim() + "%")
            ))
            .getSpec();
        return sasNptsEmlHeadRepository.findAll(spec, pageable).map(sasNptsEmlConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<SasNptsEmlHeadDto> getById(Long id) {
        return sasNptsEmlHeadRepository.findById(id).map(sasNptsEmlConverter::toDetailDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlHeadDto createByFactory(Long factoryId) {
        AssertionUtils.must(factoryId != null, "加工厂必填");
        Factory factory = factoryRepository.findById(factoryId)
            .orElseThrow(() -> BusinessException.of("加工厂不存在"));
        SasNptsEmlHead head = new SasNptsEmlHead();
        head.setFactory(factory);
        head = sasNptsEmlHeadRepository.save(head);
        return sasNptsEmlConverter.toDetailDto(head);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;

        // 校验：是否被排产记录使用
        var usedInSchedules = productionScheduleRepository.countByEmlHeadId(id);
        AssertionUtils.must(usedInSchedules == 0, "手册正在被 " + usedInSchedules + " 个排产记录使用，无法删除");

        // 校验：是否被走货计划使用
        var usedInShipments = bulkShipmentRepository.countByEmlHeadId(id);
        AssertionUtils.must(usedInShipments == 0, "手册正在被 " + usedInShipments + " 个走货计划使用，无法删除");

        sasNptsEmlHeadRepository.deleteById(id);
    }

    /**
     * 从Excel导入加贸手册数据。
     *
     * Excel格式：4个sheet（表头、料件、成品、单损耗）
     * 业务校验：手册编号唯一性
     */
    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlImportResult importExcel(InputStream inputStream, Long headId, String originalFileName) {
        try {
            // 读取Excel文件
            byte[] data = IOUtils.toByteArray(inputStream);
            try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(data))) {

                // 1. 查找目标加贸手册
                var head = sasNptsEmlHeadRepository.findById(headId)
                    .orElseThrow(() -> BusinessException.of("加贸手册不存在"));

                // 2. 解析表头sheet
                var headKv = importSupport.parseHeadSheet(workbook);

                // 3. 业务校验：手册编号唯一性
                String emlNo = ExcelUtils.getValueByKey(headKv, "加工贸易手册编号");
                if (StringUtils.isNotBlank(emlNo)) {
                    validateEmlNoUnique(emlNo.trim(), headId);
                }

                // 4. 填充Head字段
                importSupport.fillHeadFromKeyValue(head, headKv);

                // 5. 解析子表数据：料件、成品、单损耗
                var imgs = importSupport.parseImgSheet(workbook, head);
                var exgs = importSupport.parseExgSheet(workbook, head);
                var consumes = importSupport.parseConsumeSheet(workbook, head);

                // 6. 关联子表并保存
                importSupport.setOrClearChildren(head, imgs, exgs, consumes);
                head = sasNptsEmlHeadRepository.save(head);

                // 7. 同步用量：触发关联核注清单用量重算
                syncUsageIfHasInvtHeads(head);

                // 8. 保存导入文件历史
                importSupport.saveEmlImportFile(head, data, originalFileName != null ? originalFileName : "import.xlsx");
                head = sasNptsEmlHeadRepository.save(head);

                return SasNptsEmlImportResult.ok(head.getId(), imgs.size(), exgs.size(), consumes.size());
            }
        } catch (IOException e) {
            throw BusinessException.of("导入失败：文件读取错误", e.getMessage());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw BusinessException.of("导入失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    private void validateEmlNoUnique(String emlNo, Long headId) {
        SasNptsEmlHead existingHead = sasNptsEmlHeadRepository.findByEmlNo(emlNo);
        if (existingHead != null && !Objects.equals(existingHead.getId(), headId)) {
            throw BusinessException.of("手册编号已存在于其他加贸手册，不允许重复：" + emlNo);
        }
    }

    private void syncUsageIfHasInvtHeads(SasNptsEmlHead head) {
        List<SasInvtHead> invtHeads = head.getSasInvtHeads();
        if (CollUtil.isNotEmpty(invtHeads)) {
            for (SasInvtHead invtHead : invtHeads) {
                customsManager.applyUsageFromInvt(invtHead, false);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlHeadDto submit(Long id) {
        AssertionUtils.must(id != null, "ID不能为空");
        SasNptsEmlHead head = sasNptsEmlHeadRepository.findById(id)
            .orElseThrow(() -> BusinessException.of("加贸手册不存在"));

        // 已生效状态直接返回
        if (head.getStatus() == SasNptsEmlHeadStatus.EFFECTIVE) {
            return sasNptsEmlConverter.toDetailDto(head);
        }

        // 校验：手册编号必填
        AssertionUtils.must(StringUtils.isNotBlank(head.getEmlNo()), "手册编号为空，不能提交");

        // 提交生效
        head.submit();
        head = sasNptsEmlHeadRepository.save(head);
        return sasNptsEmlConverter.toDetailDto(head);
    }

    @Transactional(readOnly = true)
    public List<SysFileDto> listFilesByEmlHeadId(Long headId) {
        if (headId == null) return List.of();
        SasNptsEmlHead head = sasNptsEmlHeadRepository.require(headId);
        List<SysFileDto> result = new ArrayList<>();
        for (SasInvtHeadFileHistory h : head.getFileHistorys()) {
            if (h.getSysFile() != null) {
                result.add(sysFileConverter.toDto(h.getSysFile()));
            }
        }
        result.sort(Comparator.comparing(SysFileDto::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listSchedulesByEmlHeadId(Long emlHeadId) {
        if (emlHeadId == null) return List.of();
        return productionScheduleRepository.findByEmlHeadId(emlHeadId)
            .stream()
            .map(productionScheduleConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindSchedulesToEml(Long emlHeadId, List<Long> scheduleIds) {
        AssertionUtils.must(emlHeadId != null, "手册ID不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(scheduleIds), "请选择要关联的排产记录");
        var head = sasNptsEmlHeadRepository.findById(emlHeadId)
            .orElseThrow(() -> BusinessException.of("加贸手册不存在"));
        var schedules = productionScheduleRepository.findAllById(scheduleIds);
        for (var schedule : schedules) {
            schedule.setEmlHead(head);
        }
        productionScheduleRepository.saveAll(schedules);
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listAvailableSchedules(Long factoryId) {
        if (factoryId == null) return List.of();
        return productionScheduleRepository.findByFactoryIdAndEmlHeadIsNull(factoryId)
            .stream()
            .map(productionScheduleConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AvailableEmlImgDto> listAvailableImgs(String searchText) {
        List<SasNptsEmlImg> imgs;

        if (StringUtils.isNotBlank(searchText)) {
            imgs = sasNptsEmlImgRepository.searchByHeadStatusAndText(
                SasNptsEmlHeadStatus.EFFECTIVE,
                searchText.trim()
            );
        } else {
            imgs = sasNptsEmlImgRepository.findByHeadStatus(SasNptsEmlHeadStatus.EFFECTIVE);
        }

        return imgs.stream()
            .map(img -> {
                var dto = new AvailableEmlImgDto();
                var head = img.getSasNptsEmlHead();
                dto.setEmlHeadId(head.getId());
                dto.setEmlNo(head.getEmlNo());
                dto.setBizopEtpsNm(head.getBizopEtpsNm());
                dto.setGdsSeqNo(img.getGdsSeqNo());
                dto.setGdsMtno(img.getGdsMtno());
                dto.setGdeCd(img.getGdeCd());
                dto.setGdsNm(img.getGdsNm());
                dto.setDclQty(img.getDclQty());
                dto.setImpQty(img.getImpQty());
                dto.setExpConsumeQty(img.getExpConsumeQty());
                dto.setTheorRemainImpQty(img.getTheorRemainImpQty());
                dto.setEndprdGdsSpcfModelDesc(img.getEndprdGdsSpcfModelDesc());
                return dto;
            })
            .toList();
    }

}
