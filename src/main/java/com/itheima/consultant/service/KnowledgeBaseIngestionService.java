package com.itheima.consultant.service;

import dev.langchain4j.community.store.embedding.redis.RedisEmbeddingStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeBaseIngestionService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeBaseIngestionService.class);

    private final EmbeddingModel embeddingModel;
    private final RedisEmbeddingStore redisEmbeddingStore;

    public KnowledgeBaseIngestionService(EmbeddingModel embeddingModel, RedisEmbeddingStore redisEmbeddingStore) {
        this.embeddingModel = embeddingModel;
        this.redisEmbeddingStore = redisEmbeddingStore;
    }

    /**
     * 将 classpath:/content 下的 PDF 文档导入 Redis 向量库。
     * 这是一个手动预热任务，不应该在每次普通启动时自动执行。
     */
    public int ingestClasspathContent() {
        List<Document> documents = ClassPathDocumentLoader.loadDocuments(
                "content",
                new ApachePdfBoxDocumentParser()
        );

        DocumentSplitter splitter = DocumentSplitters.recursive(500, 100);
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore)
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .build();

        log.info("Starting knowledge base ingestion, document count: {}", documents.size());
        ingestor.ingest(documents);
        log.info("Knowledge base ingestion finished");
        return documents.size();
    }
}
