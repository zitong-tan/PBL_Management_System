package edu.software.PBL_Management_System.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.software.PBL_Management_System.dto.ChatRequest;
import edu.software.PBL_Management_System.dto.DemandXmindDTO;
import edu.software.PBL_Management_System.mapper.DemandXmindMapper;
import edu.software.PBL_Management_System.service.XmindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 向Dify发送项目信息，获取json格式数据
 * 给前端返回json数据，由前端渲染成思维导图
 */
@Service
@Slf4j
public class XmindServiceImpl implements XmindService {

    @Autowired
    private DemandXmindMapper demandXmindMapper;
    /**
     * Dify API 基础URL，从配置文件读取
     * 默认值: http://localhost/v1
     */
    @Value("${dify.api.base-url:http://localhost/v1}")
    private String difyBaseUrl;

    /**
     * Dify API 密钥，从配置文件读取
     * 必须在application.properties或application.yml中配置
     */
    @Value("${dify.api.xmind.key}")
    private String difyApiKey;

    /**
//     * WebClient 实例，用于发送HTTP请求
//     */

    private final WebClient webClient;

    /**
     * JSON序列化/反序列化工具
     */
    private final ObjectMapper objectMapper;

    /**
     * 构造函数 - 初始化WebClient和ObjectMapper
     */
    public XmindServiceImpl() {
        // 创建WebClient实例，配置超时时间
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)) // 设置最大内存缓冲区1MB
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 发送项目信息给Dify，阻塞模式
     *
     * @param request 项目信息
     * @return json格式数据
     */
    @Override
    public String xmind(ChatRequest request) {
        log.info("开始调用Dify生成思维导图");

        try {
            //准备发送给Dify的请求数据
            Map<String,Object> difyRequest = prepareDifyRequest(request);

            // 发送POST请求到Dify API
            String response = webClient.post()
                    .uri(difyBaseUrl + "/chat-messages")  // Dify聊天消息API端点
                    .header("Authorization", "Bearer " + difyApiKey)  // 设置认证头
                    .header("Content-Type", "application/json")       // 设置内容类型
                    .bodyValue(difyRequest)  // 设置请求体
                    .retrieve()  // 开始请求
                    .bodyToMono(String.class)  // 转换响应为String
                    .timeout(Duration.ofSeconds(60))  // 设置60秒超时
                    .block();  // 阻塞等待响应

            // 输出Dify返回的响应到控制台
            log.info("=== Dify API 响应成功 ===");

            // 解析响应数据
            try {
                // 创建DemandXmindDTO对象
                DemandXmindDTO demandXmindDTO = new DemandXmindDTO();
                
                // 从请求中获取demandId (前端在请求生成思维导图时应该传一个需求ID，将思维导图和扩展的需求与ID绑定)
                if (request.getInputs() != null && request.getInputs().containsKey("demandId")) {
                    String demandIdStr = (String) request.getInputs().get("demandId");
                    demandXmindDTO.setDemandId(Long.parseLong(demandIdStr));
                }
                
                // 设置思维导图数据
                demandXmindDTO.setMindmap(response);
                
                // 可以从response中提取描述信息，这里简化处理
                demandXmindDTO.setDescription(request.getQuery());
                
                // 保存到数据库
                //int result = demandXmindMapper.insertDemandXmind(demandXmindDTO);
                //log.info("思维导图数据已保存到数据库，影响行数: {}", result);
            } catch (Exception e) {
                log.error("保存思维导图数据到数据库失败: {}", e.getMessage());
                // 继续返回响应，不影响前端获取数据
            }
            
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Dify 生成思维导图失败", e);
        }
    }




    /**
     * 准备发送给Dify的请求数据
     * 将前端的ChatRequest转换为Dify API所需的格式
     *
     * @param request 前端聊天请求
     * @return Map<String, Object> Dify API请求格式
     */
    private Map<String,Object> prepareDifyRequest(ChatRequest request){
        //准备Dify请求数据
        Map<String,Object> difyRequest = new HashMap<>();

        // 设置必要的请求参数
        difyRequest.put("query", request.getQuery());  // 用户查询内容
        difyRequest.put("inputs", request.getInputs() != null ? request.getInputs() : new HashMap<>());  // 输入参数
        difyRequest.put("response_mode", request.getResponseMode());  // 响应模式
        difyRequest.put("user", request.getUser());  // 用户标识
        difyRequest.put("conversation_id", request.getConversationId());  // 会话ID

        // 如果有文件附件，添加到请求中
        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            difyRequest.put("files", request.getFiles());

        }
        // 是否自动生成会话名称
        difyRequest.put("auto_generate_name", request.getAutoGenerateName());
        return difyRequest;
    }
}
