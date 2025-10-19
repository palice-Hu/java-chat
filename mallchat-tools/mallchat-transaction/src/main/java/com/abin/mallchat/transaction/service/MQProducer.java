package com.abin.mallchat.transaction.service;

import com.abin.mallchat.transaction.annotation.SecureInvoke;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

/**
 * Description: 发送mq工具类
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-08-12
 */
@Slf4j
public class MQProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

//    public void sendMsg(String topic, Object body) {
//        Message<Object> build = MessageBuilder.withPayload(body).build();
//        rocketMQTemplate.send(topic, build);
//    }
    public void sendMsg(String topic, Object message) {
        try {
            // 打印消息大小和内容（敏感信息脱敏）
            String msgStr = JSON.toJSONString(message);
            log.info("准备发送消息 - Topic: {}, 消息大小: {} bytes, 消息内容: {}",
                    topic, msgStr.getBytes().length, maskSensitiveInfo(msgStr));

            long startTime = System.currentTimeMillis();
            SendResult result = rocketMQTemplate.syncSend(topic, message);
            long costTime = System.currentTimeMillis() - startTime;

            log.info("消息发送结果 - Topic: {}, 耗时: {}ms, 结果: {}",
                    topic, costTime, result);

        } catch (Exception e) {
            log.error("消息发送失败 - Topic: {}, 错误信息: {}", topic, e.getMessage(), e);
            throw e;
        }
    }
    private String maskSensitiveInfo(String content) {
        // 对敏感信息进行脱敏处理
        return content.replaceAll("(\"password\":\")([^\"]+)(\")", "$1***$3");
    }

    /**
     * 发送可靠消息，在事务提交后保证发送成功
     *
     * @param topic
     * @param body
     */
    @SecureInvoke
    public void sendSecureMsg(String topic, Object body, Object key) {
        Message<Object> build = MessageBuilder
                .withPayload(body)
                .setHeader("KEYS", key)
                .build();
        rocketMQTemplate.send(topic, build);
    }
}
