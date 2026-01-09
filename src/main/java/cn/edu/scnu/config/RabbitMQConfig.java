package cn.edu.scnu.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 1. 定义交换机名称
    public static final String USER_EXCHANGE = "user-exchange";

    // 2. 定义队列名称
    public static final String EMAIL_QUEUE = "email-queue";

    // 3. 定义 Routing Key
    public static final String REGISTER_ROUTING_KEY = "register";

    /**
     * 定义队列
     * durable: 是否持久化（默认 true）
     */
    @Bean
    public Queue emailQueue() {
        return new Queue(EMAIL_QUEUE, true);
    }

    /**
     * 定义 Direct 模式交换机
     */
    @Bean
    public DirectExchange userExchange() {
        return new DirectExchange(USER_EXCHANGE, true, false);
    }

    /**
     * 绑定队列和交换机，并指定 Routing Key
     */
    @Bean
    public Binding bindingRegister() {
        return BindingBuilder.bind(emailQueue())
                .to(userExchange())
                .with(REGISTER_ROUTING_KEY);
    }
}
