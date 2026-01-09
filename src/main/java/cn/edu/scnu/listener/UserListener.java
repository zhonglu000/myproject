package cn.edu.scnu.listener;

import cn.edu.scnu.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 用户消息监听器
 */
@Component
@RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
public class UserListener {

    /**
     * 处理注册成功的邮件发送任务
     * @param userId 接收到的用户ID
     */
    @RabbitHandler
    public void handleRegisterMessage(Integer userId) {
        // 1. 模拟业务处理过程
        System.out.println("【消息队列】收到注册成功的消息，用户ID为: " + userId);
        
        // 2. 执行耗时操作：发送欢迎邮件
        System.out.println("正在给用户 [" + userId + "] 发送欢迎邮件...");
        
        try {
            // 模拟发送邮件的网络延迟
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("【消息队列】用户 [" + userId + "] 的欢迎邮件发送完成！");
    }
}