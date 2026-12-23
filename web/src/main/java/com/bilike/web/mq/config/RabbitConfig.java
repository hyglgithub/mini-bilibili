package com.bilike.web.mq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * RabbitMQ 交换机、队列与绑定关系配置。
 */
@Configuration
@EnableRabbit  // 启用 RabbitMQ 注解支持
public class RabbitConfig {

    /**
     * 定义队列名称常量
     */
    public static final String DYNAMIC_QUEUE = "DynamicQueue";

    // 创建队列 Bean
    /**
     * 声明动态通知消息队列。
     *
     * @return 队列对象
     */
    @Bean
    public Queue dynamicQueue() {
        return new Queue(DYNAMIC_QUEUE, true); // 队列持久化
    }

    // 创建绑定 Bean，绑定队列和交换机，使用主题交换机（TopicExchange）
    /**
     * 绑定动态通知交换机与队列。
     *
     * @param queue 队列
     * @param exchange exchange 参数
     * @return Binding对象
     */
    @Bean
    public Binding bindingDynamicQueue(@Qualifier("dynamicQueue") Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(DYNAMIC_QUEUE); // 绑定队列与交换机
    }

    // 创建交换机 Bean
    /**
     * 声明业务交换机。
     *
     * @return TopicExchange对象
     */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange("topicExchange"); // 创建名为 "topicExchange" 的 TopicExchange
    }

    // 创建 RabbitTemplate Bean，用于发送消息
    /**
     * 构造 RabbitTemplate Bean。
     *
     * @param connectionFactory connectionFactory 参数
     * @return RabbitTemplate对象
     */
    @Bean
    public RabbitTemplate rabbitTemplate(org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        // 你可以在这里设置 RabbitTemplate 的其他配置
        return rabbitTemplate;
    }

    /**
     * 声明用户行为消息队列。
     *
     * @return 队列对象
     */
    @Bean
    public Queue behaviorQueue() {
        return new Queue("user.behavior.queue", true);  // 队列持久化
    }

}

