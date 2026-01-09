package cn.edu.scnu.service;

import cn.edu.scnu.common.MD5Util;
import cn.edu.scnu.config.RabbitMQConfig;
import cn.edu.scnu.entity.TbUser;
import cn.edu.scnu.mapper.UserMapper;
import cn.edu.scnu.listener.UserListener;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, TbUser> {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public TbUser findUserByUsername(String username){
        QueryWrapper<TbUser> queryWrapper = new QueryWrapper<TbUser>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }

    public TbUser login(String username, String password) {
        TbUser user = findUserByUsername(username);
        if (user != null && user.getPwd().equals(MD5Util.md5(password))) {
            return user;
        }
        return null;
    }

    /**
     * 用户注册
     * 修改说明：注册成功后，通过 RabbitMQ 发送异步消息
     */
    public boolean register(TbUser user) {
        // 1. 检查用户名是否已存在
        TbUser existUser = findUserByUsername(user.getUsername());
        if (existUser != null) {
            return false;
        }

        // 2. 密码加密
        user.setPwd(MD5Util.md5(user.getPwd()));

        // 3. 保存到数据库
        boolean isSaved = this.save(user);

        // 4. 发送消息到 RabbitMQ
        if (isSaved) {
            try {
                // 使用配置类定义的常量发送消息
                rabbitTemplate.convertAndSend(RabbitMQConfig.USER_EXCHANGE, RabbitMQConfig.REGISTER_ROUTING_KEY, user.getUserId());
                System.out.println("MQ消息已发送，用户ID: " + user.getUserId());
            } catch (Exception e) {
                // 发送消息失败不应该回滚注册，记录错误即可
                e.printStackTrace();
            }
        }

        return isSaved;
    }
}