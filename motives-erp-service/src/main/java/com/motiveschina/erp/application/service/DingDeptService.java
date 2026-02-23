package com.motiveschina.erp.application.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.motiveschina.erp.application.converter.DingDeptConvertor;
import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.application.model.dto.DingDeptQuery;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DingDeptService {

    private final DingDeptRepository dingDeptRepository;
    private final DingDeptConvertor dingDeptConvertor;
    private final DingClient dingClient;

    @Transactional(readOnly = true)
    public List<DingDept> search(DingDeptQuery query, Sort sort) {
        var spec = Specifications.query(DingDept.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .getSpec();
        return dingDeptRepository.findAll(spec, sort);
    }

    @Transactional(readOnly = true)
    public List<DingDeptDto> listTree() {
        var allDepts = dingDeptRepository.findAll(Sort.by("id").ascending())
            .stream()
            .map(dingDeptConvertor::toDto)
            .toList();

        var deptMapByDeptId = allDepts.stream()
            .filter(dept -> dept.getDeptId() != null)
            .collect(Collectors.toMap(DingDeptDto::getDeptId, dept -> dept));

        List<DingDeptDto> rootDepts = new ArrayList<>();
        for (DingDeptDto dept : allDepts) {
            if (dept.getChildren() == null) {
                dept.setChildren(new ArrayList<>());
            }
            if (dept.getParentId() == null) {
                rootDepts.add(dept);
            } else {
                var parent = deptMapByDeptId.get(dept.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(dept);
                } else {
                    rootDepts.add(dept);
                }
            }
        }

        return rootDepts;
    }

    @Transactional(rollbackFor = Exception.class)
    public int syncAllDepartments() {
        dingDeptRepository.deleteAll();
        Long rootDeptId = 1L;
        List<DingDept> deptList = new ArrayList<>();
        syncDepartmentRecursively(rootDeptId, deptList);
        dingDeptRepository.saveAll(deptList);
        log.info("同步完成，共同步 {} 个部门", deptList.size());
        return deptList.size();
    }

    private void syncDepartmentRecursively(Long deptId, List<DingDept> deptList) {
        try {
            var deptResponse = dingClient.getDeptByDeptId(deptId);
            var dingDept = new DingDept();
            dingDept.setName(deptResponse.getName());
            dingDept.setDeptId(deptResponse.getDeptId());
            dingDept.setParentId(deptResponse.getParentId());
            deptList.add(dingDept);

            JSONArray subDeptList = dingClient.getSubDeptList(deptId);
            if (subDeptList != null && !subDeptList.isEmpty()) {
                for (Object obj : subDeptList) {
                    JSONObject subDeptJson = (JSONObject) obj;
                    Long subDeptId = subDeptJson.getLong("dept_id");
                    if (subDeptId != null) {
                        syncDepartmentRecursively(subDeptId, deptList);
                    }
                }
            }
        } catch (Exception e) {
            log.error("同步部门失败, deptId={}", deptId, e);
        }
    }

}

