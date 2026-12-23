package com.bilike.web.mq.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ 消息监听器，消费媒资处理与行为消息。
 */
@Service
public class RabbitMQListener {

    /**
     * 异步消费并处理用户行为消息。
     *
     * @param behaviorMessage 行为
     */
    @RabbitListener(queues = "user.behavior.queue")
    public void processUserBehavior(String behaviorMessage) {
        // 解析消息，处理用户行为，更新标签概率
    }
}