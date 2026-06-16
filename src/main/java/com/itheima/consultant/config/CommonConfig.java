package com.itheima.consultant.config;

import dev.langchain4j.community.store.embedding.redis.RedisEmbeddingStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CommonConfig {
    @Autowired
    private ChatMemoryStore redisChatMemoryStore; // 面向接口编程，自动装配接口，实则装配的是该接口的实现类
    @Autowired
    private EmbeddingModel embeddingModel; // 向量模型
    @Autowired
    private RedisEmbeddingStore redisEmbeddingStore; // 向量数据库

    // 实现会话记忆"多用户会话隔离"(页面刷新后是新会话，配合redis实现数据持久化)
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20)
                .chatMemoryStore(redisChatMemoryStore)
                .build();
    }

    // 数据预热：将文件导入到向量数据库中，该Bean只需要加载一次，不需要每次都预热
//    @Bean
    public EmbeddingStore store() {
        // 使用"文档加载器"加载文件到向量数据库、并使用pdf"文档解析器"解析文件
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content", new ApachePdfBoxDocumentParser());
        // 构建"文档分割器"对象，每个文本块最大500个字符，相邻文本块之间重复100个字符，分隔优先级为：段落->行->句子->词
        DocumentSplitter ds = DocumentSplitters.recursive(500, 100);
        // 构建一个向量数据库的导入器，把文件进行数据切割，向量化，存储到向量数据库store中
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore)
                .documentSplitter(ds)
                .embeddingModel(embeddingModel)
                .build();
        ingestor.ingest(documents);
        return redisEmbeddingStore;
    }

    // 检索器：用于检索向量数据库中余弦相似度匹配的数据给用户
    @Bean
    public ContentRetriever contentRetriever() {
        EmbeddingStoreContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(redisEmbeddingStore)
                .minScore(0.5)
                .maxResults(3)
                .embeddingModel(embeddingModel)
                .build();
        return retriever;
    }
}