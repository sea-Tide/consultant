package com.itheima.consultant.config;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.data.redis.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.boot.autoconfigure.data.redis.LettuceClientOptionsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import java.time.Duration;

@Configuration
public class RedisClientConfig {

    /**
     * 调整 Lettuce 底层 socket 行为，减少远程 Redis 空闲连接被断开后，
     * 下一次请求复用旧连接而触发 Connection reset 的概率。
     */
    @Bean
    public LettuceClientOptionsBuilderCustomizer lettuceClientOptionsBuilderCustomizer() {
        SocketOptions socketOptions = SocketOptions.builder()
                .connectTimeout(Duration.ofSeconds(5))
                .keepAlive(true)
                .tcpNoDelay(true)
                .build();

        return clientOptions -> clientOptions
                .autoReconnect(true)
                .pingBeforeActivateConnection(true)
                .socketOptions(socketOptions);
    }

    /**
     * 放宽 Redis 命令执行超时时间，避免公网 Redis 偶发慢响应时过早失败。
     */
    @Bean
    public LettuceClientConfigurationBuilderCustomizer lettuceClientConfigurationBuilderCustomizer() {
        return clientConfiguration -> clientConfiguration.commandTimeout(Duration.ofSeconds(10));
    }

    /**
     * Spring Data Redis 默认会复用 Lettuce 共享连接。开启连接校验后，
     * 每次从共享连接取连接前会先检查连接是否还可用，不可用则重连。
     */
    @Bean
    public BeanPostProcessor lettuceConnectionFactoryPostProcessor() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof LettuceConnectionFactory lettuceConnectionFactory) {
                    lettuceConnectionFactory.setValidateConnection(true);
                }
                return bean;
            }
        };
    }
}
