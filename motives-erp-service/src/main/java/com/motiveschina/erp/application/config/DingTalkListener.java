package com.motiveschina.erp.application.config;


import com.alibaba.fastjson.JSONObject;
import com.dingtalk.open.app.api.GenericEventListener;
import com.dingtalk.open.app.api.OpenDingTalkStreamClientBuilder;
import com.dingtalk.open.app.api.message.GenericOpenDingTalkEvent;
import com.dingtalk.open.app.api.security.AuthClientCredential;
import com.dingtalk.open.app.stream.protocol.event.EventAckStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DingTalkListener {

    private final DingProperties dingProperties;
    /**
     * 监听所有钉钉事件（默认处理器）
     * @return 处理结果
     */
    public void dingTalkEvents() throws Exception {
        OpenDingTalkStreamClientBuilder
            .custom()
            .credential(new AuthClientCredential(dingProperties.getClientId(), dingProperties.getClientSecret()))
            //注册事件监听
            .registerAllEventListener(new GenericEventListener() {
                public EventAckStatus onEvent(GenericOpenDingTalkEvent event) {
                    try {
                        //事件唯一Id
                        String eventId = event.getEventId();
                        //事件类型
                        String eventType = event.getEventType();
                        //事件产生时间
                        Long bornTime = event.getEventBornTime();
                        //获取事件体
                        JSONObject bizData = event.getData();
                        //处理事件
                        //process(bizData);
                        System.out.printf(bizData.toJSONString());
                        //消费成功
                        return EventAckStatus.SUCCESS;
                    } catch (Exception e) {
                        //消费失败
                        return EventAckStatus.LATER;
                    }
                }
            })
            .build().start();
    }

    public static void main(String[] args) {
        try {
            OpenDingTalkStreamClientBuilder
                .custom()
                .credential(new AuthClientCredential("ding03kzsfh3cf1sgnog", "nxTQJ2vdAmiLzJLQJnWF8Lj4MfMTjGcRbff9pQdhBiWyOo8TACDZUHCciiypiJVf"))
                //注册事件监听
                .registerAllEventListener(new GenericEventListener() {
                    public EventAckStatus onEvent(GenericOpenDingTalkEvent event) {
                        try {
                            //事件唯一Id
                            String eventId = event.getEventId();
                            //事件类型
                            String eventType = event.getEventType();
                            //事件产生时间
                            Long bornTime = event.getEventBornTime();
                            //获取事件体
                            JSONObject bizData = event.getData();
                            //处理事件
                            //process(bizData);
                            System.out.printf(bizData.toJSONString());
                            //消费成功
                            return EventAckStatus.SUCCESS;
                        } catch (Exception e) {
                            //消费失败
                            return EventAckStatus.LATER;
                        }
                    }
                })
                .build().start();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
