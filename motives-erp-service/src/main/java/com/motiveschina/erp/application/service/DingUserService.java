package com.motiveschina.erp.application.service;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.dingtalk.api.response.OapiV2UserListResponse;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.DingUserConvertor;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.model.dto.DingUserDto;
import com.motiveschina.erp.application.model.dto.DingUserImportDto;
import com.motiveschina.erp.application.model.query.DingUserQuery;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRole;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionRepository;
import com.motiveschina.erp.domain.sys.user.position.PurchasePositionStatus;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.position.UserPurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.security.Identification;
import com.motiveschina.erp.framework.security.IdentificationToken;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 钉钉用户服务。
 * 提供用户同步、查询、授权等功能。
 */
@Service
@RequiredArgsConstructor
public class DingUserService {
    private final DingClient dingClient;
    private final AuthenticationProvider authenticationProvider;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserPurchaseResponsibilityRepository userPurchaseResponsibilityRepository;
    private final PurchasePositionRepository purchasePositionRepository;
    private final DingUserConvertor dingUserConvertor;

    @Transactional(rollbackFor = Exception.class)
    public Authentication authorize(String authCode) throws Exception {
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());
        var dingUser = syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        dingUserRepository.save(dingUser);
        var identification = new Identification(SystemConstants.PRINCIPAL_DING_USER, dingUser.getUserId());
        var authenticationToken = new IdentificationToken(identification, authCode);
        return authenticationProvider.authenticate(authenticationToken);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<DingUserDto> syncUserByUserId(String userid) {
        var getUserResponse = dingClient.getUserByUserId(userid);
        if (null != getUserResponse) {
            var dingUser = syncUser(getUserResponse);
            dingUserRepository.save(dingUser);
            return Optional.ofNullable(dingUserConvertor.toDto(dingUser));
        }
        return Optional.empty();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<DingUserDto> syncUserByDept(Long deptId) {
        var users = new ArrayList<>(syncUsersByDeptId(deptId));

        var subDeptList = dingDeptRepository.findByParentId(deptId);
        if (CollectionUtils.isNotEmpty(subDeptList)) {
            for (DingDept subDept : subDeptList) {
                if (subDept.getDeptId() != null) {
                    users.addAll(syncUserByDeptRaw(subDept.getDeptId()));
                }
            }
        }
        dingUserRepository.saveAll(users);
        return users.stream().map(dingUserConvertor::toDto).toList();
    }

    private List<DingUser> syncUserByDeptRaw(Long deptId) {
        var users = new ArrayList<>(syncUsersByDeptId(deptId));

        var subDeptList = dingDeptRepository.findByParentId(deptId);
        if (CollectionUtils.isNotEmpty(subDeptList)) {
            for (DingDept subDept : subDeptList) {
                if (subDept.getDeptId() != null) {
                    users.addAll(syncUserByDeptRaw(subDept.getDeptId()));
                }
            }
        }
        return users;
    }

    private List<DingUser> syncUsersByDeptId(Long deptId) {
        var users = new ArrayList<DingUser>();
        long cursor = 0;
        int pageSize = 100;
        OapiV2UserListResponse.PageResult resp;

        do {
            resp = dingClient.listUserByDept(deptId, cursor, pageSize);
            users.addAll(syncUsersFromResponse(resp));
            cursor = resp.getHasMore() ? resp.getNextCursor() : 0;
        } while (resp.getHasMore());

        return users;
    }

    private List<DingUser> syncUsersFromResponse(OapiV2UserListResponse.PageResult resp) {
        var users = new ArrayList<DingUser>();
        for (OapiV2UserListResponse.ListUserResponse listUserResponse : resp.getList()) {
            var tplRsp = new OapiV2UserGetResponse.UserGetResponse();
            BeanUtils.copyProperties(listUserResponse, tplRsp);
            users.add(syncUser(tplRsp));
        }
        return users;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<DingUserDto> syncUserByExcel(InputStream inputStream) throws Exception {
        var params = new ImportParams();
        params.setHeadRows(1);
        List<DingUserImportDto> rcs = ExcelImportUtil.importExcel(inputStream, DingUserImportDto.class, params);

        var users = new ArrayList<DingUser>();
        for (DingUserImportDto rc : rcs) {
            var dingUser = syncUser(rc);
            users.add(dingUser);
        }
        dingUserRepository.saveAll(users);

        var userCompleted = new ArrayList<DingUser>();
        for (DingUser user : users) {
            var dingUser = dingUserRepository.findByUserId(user.getUserId());
            dingUser.ifPresentOrElse(userCompleted::add, () -> user.setActive(false));
        }
        dingUserRepository.saveAll(userCompleted);
        return users.stream().map(dingUserConvertor::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Page<DingUserDto> query(DingUserQuery query, Pageable pageable) {
        final List<Long> deptIds = Objects.nonNull(query.getDeptId())
            ? getAllSubDeptIds(query.getDeptId(), dingDeptRepository.findAll())
            : null;
        final List<Long> userIdsByPosition = Objects.nonNull(query.getPositionId())
            ? userPurchaseResponsibilityRepository.findByPositionId(query.getPositionId()).stream()
                .map(UserPurchaseResponsibility::getUserId)
                .toList()
            : null;
        var spec = Specifications.query(DingUser.class)
            .and(Objects.nonNull(deptIds) && !deptIds.isEmpty(), (root, q, b) -> root.get("deptId").in(deptIds))
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getJobNumber()), (root, q, b) -> b.equal(root.get("jobNumber"), query.getJobNumber()))
            .and(Objects.nonNull(query.getActive()), (root, q, b) -> b.equal(root.get("active"), query.getActive()))
            .and(Objects.nonNull(userIdsByPosition) && !userIdsByPosition.isEmpty(), (root, q, b) -> root.get("id").in(userIdsByPosition))
            .getSpec();
        return dingUserRepository.findAll(spec, pageable).map(dingUserConvertor::toDto);
    }

    public List<DingUserDto> search(DingUserQuery query) {
        final List<Long> userIdsByPosition = Objects.nonNull(query.getPositionId())
            ? userPurchaseResponsibilityRepository.findByPositionId(query.getPositionId()).stream()
                .map(UserPurchaseResponsibility::getUserId)
                .toList()
            : null;
        var spec = Specifications.query(DingUser.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getJobNumber()), (root, q, b) -> b.equal(root.get("jobNumber"), query.getJobNumber()))
            .and(Objects.nonNull(query.getDeptId()), (root, q, b) -> b.equal(root.get("deptId"), query.getDeptId()))
            .and(Objects.nonNull(query.getActive()), (root, q, b) -> b.equal(root.get("active"), query.getActive()))
            .and(Objects.nonNull(userIdsByPosition) && !userIdsByPosition.isEmpty(), (root, q, b) -> root.get("id").in(userIdsByPosition))
            .getSpec();
        return dingUserRepository.findAll(spec).stream().map(dingUserConvertor::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<DingUserDto> getById(Long id) {
        return dingUserRepository.findById(id).map(dingUserConvertor::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveUserRoles(Long userId, List<Long> roleIds) {
        dingUserRepository.require(userId);
        userRoleRepository.deleteByUserId(userId);
        for (Long roleId : roleIds != null ? roleIds : List.<Long>of()) {
            var ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleRepository.save(ur);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveUserPurchasePositions(Long userId, List<Long> positionIds) {
        dingUserRepository.require(userId);
        userPurchaseResponsibilityRepository.deleteByUserId(userId);
        if (CollectionUtils.isEmpty(positionIds)) {
            return;
        }
        var positions = purchasePositionRepository.findAllById(positionIds);

        var disabledPositions = positions.stream()
                .filter(position -> position.getStatus() != PurchasePositionStatus.ENABLED)
                .toList();
        AssertionUtils.must(disabledPositions.isEmpty(),
                "采购岗位 [" + disabledPositions.stream()
                        .map(PurchasePosition::getName)
                        .collect(Collectors.joining(",")) + "] 未启用，无法分配");
        var responsibilities = positions.stream()
                .map(position -> {
                    UserPurchaseResponsibility responsibility = new UserPurchaseResponsibility();
                    responsibility.setUserId(userId);
                    responsibility.setPositionId(position.getId());
                    return responsibility;
                })
                .collect(Collectors.toList());
        userPurchaseResponsibilityRepository.saveAll(responsibilities);
    }

    private DingUser syncUser(DingUserImportDto rc) {
        var dingUser = dingUserRepository.findByUserId(rc.getUserId()).orElseGet(DingUser::new);

        dingUser.setUserId(rc.getUserId());
        dingUser.setName(rc.getName());
        dingUser.setHiredDate(rc.getEntryDate());
        dingUser.setDeptId(rc.getMainDeptId());
        dingUser.setActive(true);
        dingUser.setEmail(rc.getEmail());
        dingUser.setMobile(rc.getMobile());

        return dingUser;
    }

    private DingUser syncUser(OapiV2UserGetResponse.UserGetResponse resp) {
        var dingUser = dingUserRepository.findByUserId(resp.getUserid()).orElseGet(DingUser::new);
        dingUser.setJobNumber(resp.getJobNumber());
        Optional.ofNullable(resp.getHiredDate())
            .map(Instant::ofEpochMilli)
            .map(LocalDateTimeUtil::of)
            .map(LocalDateTime::toLocalDate)
            .ifPresent(dingUser::setHiredDate);
        dingUser.setUserId(resp.getUserid());
        dingUser.setUnionId(resp.getUnionid());
        dingUser.setAvatar(resp.getAvatar());
        dingUser.setName(resp.getName());
        dingUser.setActive(resp.getActive());
        dingUser.setEmail(resp.getEmail());
        dingUser.setMobile(resp.getMobile());
        dingUser.setTelephone(resp.getTelephone());
        dingUser.setPosition(resp.getTitle());
        dingUser.setDeptId(resp.getDeptIdList().get(0));
        dingUser.setDingDeptIds(resp.getDeptIdList() != null ? new ArrayList<>(resp.getDeptIdList()) : new ArrayList<>());
        var ext = JSONUtil.parseObj(resp.getExtension());
        dingUser.setMobile(StringUtils.firstNonBlank(resp.getMobile(), ext.get("小号", String.class)));
        dingUserRepository.save(dingUser);
        return dingUser;
    }

    private DingDept syncDeptById(Long deptId) {
        var dept = dingClient.getDeptByDeptId(deptId);
        var sysDept = dingDeptRepository.findByDeptId(dept.getDeptId()).orElseGet(DingDept::new);
        sysDept.setName(dept.getName());
        sysDept.setParentId(dept.getParentId());
        sysDept.setDeptId(dept.getDeptId());
        return sysDept;
    }

    private List<Long> getAllSubDeptIds(Long deptId, List<DingDept> allDeptList) {
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);
        collectSubDeptIds(deptId, allDeptList, deptIds);
        return deptIds;
    }

    private void collectSubDeptIds(Long parentDeptId, List<DingDept> allDeptList, List<Long> deptIds) {
        allDeptList.stream()
            .filter(subDept -> Objects.equals(parentDeptId, subDept.getParentId()))
            .forEach(subDept -> {
                if (subDept.getDeptId() != null) {
                    deptIds.add(subDept.getDeptId());
                    collectSubDeptIds(subDept.getDeptId(), allDeptList, deptIds);
                }
            });
    }
}