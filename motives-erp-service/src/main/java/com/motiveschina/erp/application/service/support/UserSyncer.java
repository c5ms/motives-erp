package com.motiveschina.erp.application.service.support;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.domain.sys.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserSyncer {

    private final UserRepository userRepository;

    public User syncUser(OapiV2UserGetResponse.UserGetResponse resp) {
        var user = userRepository.findByDingUserId(resp.getUserid()).orElseGet(User::new);
        user.setJobNumber(resp.getJobNumber());
        Optional.ofNullable(resp.getHiredDate())
            .map(Instant::ofEpochMilli)
            .map(LocalDateTimeUtil::of)
            .map(LocalDateTime::toLocalDate)
            .ifPresent(user::setHiredDate);
        user.setDingUserId(resp.getUserid());
        user.setDingUnionId(resp.getUnionid());
        user.setAvatar(resp.getAvatar());
        user.setName(resp.getName());
        user.setActive(resp.getActive());
        user.setEmail(resp.getEmail());
        user.setMobile(resp.getMobile());
        user.setTelephone(resp.getTelephone());
        user.setDingDeptId(resp.getDeptIdList().get(0));
        var ext = JSONUtil.parseObj(resp.getExtension());
        user.setMobile(StringUtils.firstNonBlank(resp.getMobile(), ext.get("小号", String.class)));
        userRepository.save(user);
        return user;
    }
}
