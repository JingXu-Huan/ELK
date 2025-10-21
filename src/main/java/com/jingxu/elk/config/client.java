package com.jingxu.elk.config;

import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author jingxu
 * @Date 2025/10/21 10:20
 * @PackageName:com.jingxu.elk.config
 * @ClassName: client
 * @Description: Elasticsearch客户端配置
 * @Version 1.0.0
 */
@Configuration
public class client {
    
    @Bean
    public RestHighLevelClient restHighLevelClient() {
        RestClientBuilder builder = RestClient.builder(
                new HttpHost("192.168.128.129", 9200, "http")
        );
        return new RestHighLevelClient(builder);
    }
}
