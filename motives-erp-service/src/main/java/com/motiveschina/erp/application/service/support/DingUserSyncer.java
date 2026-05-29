package com.motiveschina.erp.application.service.support;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DingUserSyncer {

    private final DingUserRepository dingUserRepository;

    public DingUser syncUser(OapiV2UserGetResponse.UserGetResponse resp) {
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
        dingUserRepository.save(dingUser);
        return dingUser;
    }
}
