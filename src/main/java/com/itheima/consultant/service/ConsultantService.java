package com.itheima.consultant.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

// 通过注解创建代理对象，config中的配置类自动代理太过麻烦
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT, // EXPLICIT：手动装配;  AUTOMATIC：自动装配
//        chatModel = "openAiChatModel", // "阻塞式调用"的大模型
        streamingChatModel = "openAiStreamingChatModel", // "流式调用"的大模型
//        chatMemory = "chatMemory", // 配置会话记忆Bean对象(单用户会话隔离)
        chatMemoryProvider = "chatMemoryProvider", // 配置会话记忆Bean对象(多用户会话隔离)
        contentRetriever = "contentRetriever", // 向量数据库检索对象
        tools = "reservationTool" // AI根据用户需求自动调用其中的@Tool方法
)
public interface ConsultantService {
    // 阻塞式调用
//    public String chat(@MemoryId Integer id, @UserMessage String message);


    // 流式调用
//    @SystemMessage("你是阿豪的ai应用工程师学习助手！") // 简单提示词
    @SystemMessage(fromResource = "system.txt") // 引用文件中的系统提示词
//    @UserMessage("你是阿豪的ai应用工程师学习助手！{{it}}") // it是固定的，往it位置拼接用户消息，与前半段系统消息一起连接发送给大模型
//    @UserMessage("你是阿豪的ai应用工程师学习助手！{{msg}}") // 形参位置使用@V("msg") 可以修改it为msg(任意对应字母)
    public Flux<String> chat(@MemoryId String memoryId, @UserMessage String message); // 参数超过1个时，需要用注解标识id和用户消息
}
