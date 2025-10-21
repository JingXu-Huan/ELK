package com.jingxu.elk;

import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.xcontent.XContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@SpringBootTest
class ElkApplicationTests {
    /**
     * 此方法演示了如何创建一个嵌套结构的索引库
     * <p>
     * 其中 name 是嵌套字段
     *
     */
    @Autowired
    private RestHighLevelClient client;

    @Test
    void createIndex() throws IOException {
        CreateIndexRequest request = new CreateIndexRequest("users");
        Map<String, Object> properties = new HashMap<>();
        //定义nameMap来存储嵌套结构
        HashMap<String, Object> nameMap = new HashMap<>();
        nameMap.put("firstName", Map.of(
                "type", "text",
                "analyzer", "ik_smart"
        ));

        nameMap.put("lastName", Map.of(
                "type", "text",
                "analyzer", "ik_smart"
        ));

        // name字段需要指定为object类型
        // 将 nameMap 放入 properties
        properties.put("name", Map.of("type", "object", "properties", nameMap));
        properties.put("age", Map.of("type", "byte"));
        properties.put("email", Map.of("type", "text"));
        // 将 properties 放入最终的 mapping
        Map<String, Object> mapping = Map.of("properties", properties);

        request.mapping(mapping);
        CreateIndexResponse response = client.indices().create(request, RequestOptions.DEFAULT);
        System.out.println(response.isAcknowledged());
    }
    @Test
    void getIndex() throws IOException {
        GetIndexRequest request = new GetIndexRequest("users");
        boolean exists = client.indices().exists(request, RequestOptions.DEFAULT);
        
        if(exists){
            System.out.println("存在此索引库");
        }else{
            System.out.println("不存在此索引库");
        }
    }
    @Test
    void deleteIndex() throws IOException {
        DeleteIndexRequest request = new DeleteIndexRequest("users");
        AcknowledgedResponse response = client.indices().delete(request, RequestOptions.DEFAULT);
        System.out.println("Deleted: " + response.isAcknowledged());
    }
    
    // ========== 文档操作测试 ==========
    
    /**
     * 添加文档 - 创建用户文档
     * <p>需要指定文档的id即可</p>
     */
    @Test
    void addDocument() throws IOException {
        // 准备文档数据
        Map<String, Object> name = new HashMap<>();
        name.put("firstName", "张三");
        name.put("lastName", "李四");
        
        Map<String, Object> document = new HashMap<>();
        document.put("name", name);
        document.put("age", 25);
        document.put("email", "zhangsan@example.com");
        
        // 创建索引请求
        IndexRequest request = new IndexRequest("users")
                .id("1")  // 指定文档ID
                .source(document, XContentType.JSON);
        
        // 执行添加操作
        IndexResponse response = client.index(request, RequestOptions.DEFAULT);
        
        System.out.println("文档添加成功，ID: " + response.getId());
        System.out.println("文档版本: " + response.getVersion());
    }
    
    /**
     * 查询文档 - 根据ID获取文档
     * <p>需要在 request中指定 索引库及其文档 id</p>
     *
     */
    @Test
    void getDocument() throws IOException {
        GetRequest request = new GetRequest("users", "1");
        
        GetResponse response = client.get(request, RequestOptions.DEFAULT);
        
        if (response.isExists()) {
            System.out.println("找到文档:");
            System.out.println("ID: " + response.getId());
            System.out.println("版本: " + response.getVersion());
            System.out.println("内容: " + response.getSourceAsString());
        } else {
            System.out.println("文档不存在");
        }
    }
    
    /**
     * 更新文档 - 修改用户信息
     * <p>需要指定索引库及其文档 id</p>
     */
    @Test
    void updateDocument() throws IOException {
        // 准备更新数据
        Map<String, Object> name = new HashMap<>();
        name.put("firstName", "王五");
        name.put("lastName", "赵六");
        
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", name);
        updateData.put("age", 30);
        updateData.put("email", "wangwu@example.com");
        
        // 创建更新请求
        UpdateRequest request = new UpdateRequest("users", "1")
                .doc(updateData, XContentType.JSON);
        
        // 执行更新操作
        UpdateResponse response = client.update(request, RequestOptions.DEFAULT);
        
        System.out.println("文档更新成功，ID: " + response.getId());
        System.out.println("新版本: " + response.getVersion());
    }
    
    /**
     * 删除文档 - 根据ID删除文档
     * <p>需要指定索引库及其文档 id</p>
     */
    @Test
    void deleteDocument() throws IOException {
        DeleteRequest request = new DeleteRequest("users", "1");
        
        DeleteResponse response = client.delete(request, RequestOptions.DEFAULT);
        
        System.out.println("文档删除成功，ID: " + response.getId());
        System.out.println("删除结果: " + response.getResult());
    }
    
    /**
     * 批量添加文档 - 添加多个用户
     * <p>需要指定索引库及其文档 id</p>
     */
    @Test
    void batchAddDocuments() throws IOException {
        // 准备多个文档数据
        Map[] documents = new Map[3];
        
        // 文档1
        Map<String, Object> name1 = new HashMap<>();
        name1.put("firstName", "小明");
        name1.put("lastName", "李");
        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("name", name1);
        doc1.put("age", 22);
        doc1.put("email", "xiaoming@example.com");
        documents[0] = doc1;
        
        // 文档2
        Map<String, Object> name2 = new HashMap<>();
        name2.put("firstName", "小红");
        name2.put("lastName", "王");
        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("name", name2);
        doc2.put("age", 24);
        doc2.put("email", "xiaohong@example.com");
        documents[1] = doc2;
        
        // 文档3
        Map<String, Object> name3 = new HashMap<>();
        name3.put("firstName", "小刚");
        name3.put("lastName", "张");
        Map<String, Object> doc3 = new HashMap<>();
        doc3.put("name", name3);
        doc3.put("age", 26);
        doc3.put("email", "xiaogang@example.com");
        documents[2] = doc3;
        
        // 批量添加文档
        for (int i = 0; i < documents.length; i++) {
            IndexRequest request = new IndexRequest("users")
                    .id(String.valueOf(i + 2))  // ID从2开始
                    .source(documents[i], XContentType.JSON);
            IndexResponse response = client.index(request, RequestOptions.DEFAULT);
            System.out.println("批量添加文档 " + (i + 1) + "，ID: " + response.getId());
        }
        
        System.out.println("批量添加完成！");
    }
    
}
