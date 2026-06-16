package com.itheima.consultant.dao;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;

@Repository
public class RedisChatMemoryStore implements ChatMemoryStore { // 实现会话记忆仓库这个接口，把用户消息存储到redis中实现数据持久化
    @Autowired
    private StringRedisTemplate stringRedisTemplate; // 自动装配redis对象

    // 获取会话消息
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        // 1、把redis中的json数据通过memoryId获取出来
        String json = stringRedisTemplate.opsForValue().get(memoryId.toString());
        // 2、把json数据转化成list集合
        List<ChatMessage> list = ChatMessageDeserializer.messagesFromJson(json);
        return list;
    }

    // 更新会话消息
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        // 1、list转json数据
        String json = ChatMessageSerializer.messagesToJson(list);
        // 2、把json数据存储到redis中，存储时间1天
        stringRedisTemplate.opsForValue().set(memoryId.toString(), json, Duration.ofDays(1));
    }

    // 删除会话消息
    @Override
    public void deleteMessages(Object memoryId) {
        // 根据memoryId删除redis中的消息
        stringRedisTemplate.delete(memoryId.toString());
    }
}
