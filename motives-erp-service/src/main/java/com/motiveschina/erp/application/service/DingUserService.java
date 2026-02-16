package com.motiveschina.erp.application.service;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.dingtalk.api.response.OapiV2UserListResponse;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.application.model.dto.DingUserImportDto;
import com.motiveschina.erp.application.model.dto.DingUserQuery;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.sys.user.DingDept;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.PrincipalAuthenticationToken;
import lombok.RequiredArgsConstructor;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.framework.core.Specifications;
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

@Service
@RequiredArgsConstructor
public class DingUserService {
    private final DingClient dingClient;
    private final AuthenticationProvider authenticationProvider;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;

    @Transactional(rollbackFor = Exception.class)
    public DingUser loginByAuthCode(String authCode) throws Exception {
        var token = dingClient.getUserTokenForSso(authCode);
        var ssoUserInfo = dingClient.getUserForSso(token.getAccessToken());
        var unionIdResponse = dingClient.getUserByUnionId(ssoUserInfo.getUnionId());
        var getUserResponse = dingClient.getUserByUserId(unionIdResponse.getUserid());
        var dingUser = syncUser(getUserResponse);
        dingUser.setLastLoginTime(LocalDateTimeUtil.now());
        dingUserRepository.save(dingUser);
        return dingUser;
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<DingUser> syncUserByUserId(String userid) {
        var getUserResponse = dingClient.getUserByUserId(userid);
        if (null != getUserResponse) {
            var dingUser = syncUser(getUserResponse);
            dingUserRepository.save(dingUser);
            return Optional.ofNullable(dingUser);
        }
        return Optional.empty();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<DingUser> syncUserByDept(Long deptId) {
        var users = new ArrayList<>(syncUsersByDeptId(deptId));

        var subDeptList = dingDeptRepository.findByParentId(deptId);
        if (CollectionUtils.isNotEmpty(subDeptList)) {
            for (DingDept subDept : subDeptList) {
                if (subDept.getDeptId() != null) {
                    users.addAll(syncUserByDept(subDept.getDeptId()));
                }
            }
        }
        dingUserRepository.saveAll(users);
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
    public List<DingUser> syncUserByExcel(InputStream inputStream) throws Exception {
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
            var dingUser = syncUserByUserId(user.getUserId());
            dingUser.ifPresentOrElse(userCompleted::add, () -> user.setActive(false));
        }
        dingUserRepository.saveAll(userCompleted);
        return users;
    }

    @Transactional(readOnly = true)
    public Page<DingUser> query(DingUserQuery query, Pageable pageable) {
        final List<Long> deptIds = Objects.nonNull(query.getDeptId())
            ? getAllSubDeptIds(query.getDeptId(), dingDeptRepository.findAll())
            : null;
        var spec = Specifications.query(DingUser.class)
            .and(Objects.nonNull(deptIds) && !deptIds.isEmpty(), (root, q, b) -> root.get("deptId").in(deptIds))
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getActive()), (root, q, b) -> b.equal(root.get("active"), query.getActive()))
            .getSpec();
        return dingUserRepository.findAll(spec, pageable);
    }

    private DingUser syncUser(DingUserImportDto rc) {
        // 根据用户ID查找现有用户，如果不存在则创建新用户
        var dingUser = dingUserRepository.findByUserId(rc.getUserId()).orElseGet(DingUser::new);

        // 设置基本信息
        dingUser.setUserId(rc.getUserId());

        // 优先使用英文名，如果为空则使用用户ID
        dingUser.setName(rc.getName());

        // 设置入职时间和部门信息
        dingUser.setHiredDate(rc.getEntryDate());
        dingUser.setDeptId(rc.getMainDeptId());
        dingUser.setActive(true); // 默认启用
        // 邮箱 手机 座机 小号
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
        var ext = JSONUtil.parseObj(resp.getExtension());
        dingUser.setMobile(StringUtils.firstNonBlank(resp.getMobile(), ext.get("小号", String.class)));

//        // sync all depts by the user
//        var dingDepts = new ArrayList<DingDept>();
//        for (OapiV2DepartmentListparentbyuserResponse.DeptParentResponse deptParentResponse : dingClient.listDeptByUserId(resp.getUserid()).getParentList()) {
//            for (Long deptId : CollectionUtil.reverse(deptParentResponse.getParentDeptIdList())) {
//                var dingDept = syncDeptById(deptId);
//                dingDepts.add(dingDept);
//            }
//        }
//        dingDeptRepository.saveAll(dingDepts);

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

    public Authentication authorize(DingUser dingUser, String authCode) {
        // 应用内部授权
        var principal = new Principal(SystemConstants.PRINCIPAL_DING_USER, dingUser.getUserId());
        var authenticationToken = new PrincipalAuthenticationToken(principal, authCode);
        return authenticationProvider.authenticate(authenticationToken);
    }


}
