package com.itheima.consultant.config;

import com.itheima.consultant.service.KnowledgeBaseIngestionService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KnowledgeBaseIngestionConfig {

    /**
     * 仅当启动参数显式打开时才执行知识库预热。
     * 示例：--consultant.knowledge-base.ingest-on-startup=true
     */
    @Bean
    @ConditionalOnProperty(prefix = "consultant.knowledge-base", name = "ingest-on-startup", havingValue = "true")
    public ApplicationRunner knowledgeBaseIngestionRunner(KnowledgeBaseIngestionService ingestionService) {
        return args -> ingestionService.ingestClasspathContent();
    }
}
