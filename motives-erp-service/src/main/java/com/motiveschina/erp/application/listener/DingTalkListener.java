package com.motiveschina.erp.application.listener;


import com.alibaba.fastjson.JSONObject;
import com.dingtalk.open.app.api.OpenDingTalkStreamClientBuilder;
import com.dingtalk.open.app.api.security.AuthClientCredential;
import com.dingtalk.open.app.stream.protocol.event.EventAckStatus;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.domain.approval.DingApproval;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
//@Component
@RequiredArgsConstructor
public class DingTalkListener implements CommandLineRunner {

    private final DingProperties dingProperties;

    private final ApprovalManager approvalManager;;

    // 心跳时间：记录核心逻辑最后一次活跃的时间
    private LocalDateTime lastActiveTime = LocalDateTime.now();

    @Override
    public void run(String... args) {
        dingTalkEvents();
    }

    public void dingTalkEvents() {
        try {
            lastActiveTime =  LocalDateTime.now();
            OpenDingTalkStreamClientBuilder
                .custom()
                .credential(new AuthClientCredential(dingProperties.getClientId(), dingProperties.getClientSecret()))
                //注册事件监听
                .registerAllEventListener(event -> {
                    try {
                        lastActiveTime =  LocalDateTime.now();
                        //获取事件体
                        JSONObject bizData = event.getData();
                        log.info("钉钉stream事件执行{}", bizData.toJSONString());
                        //处理事件
                        DingApproval dingApproval = new DingApproval();
                        dingApproval.setProcessInstanceId(bizData.getString("processInstanceId"));
                        approvalManager.refreshFromProcessInstance(dingApproval);
                        //消费成功
                        return EventAckStatus.SUCCESS;
                    } catch (Exception e) {
                        log.error("钉钉事件执行失败", e);
                        return EventAckStatus.LATER;
                    }
                })
                .build().start();
        } catch (Exception e) {
            log.error("启动钉钉事件监听失败", e);
        }
    }

    /**
     * 获取监控
     */
    public String getMonitorInfo() {
        //可以考虑钉钉表的数据最后更新时间与lastActiveTime做比较,相差太大,就可以客户端断开有问题。
        return lastActiveTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
