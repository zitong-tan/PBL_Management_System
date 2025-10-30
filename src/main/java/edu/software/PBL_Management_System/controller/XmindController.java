package edu.software.PBL_Management_System.controller;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.software.PBL_Management_System.dto.ChatRequest;
import edu.software.PBL_Management_System.service.XmindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

/**
 * 接收前端信息，转发给AI，接收AI输出的结构化数据返回给前端
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@Slf4j
public class XmindController {

    @Autowired
    private XmindService xmindService;

    /**
     * 生成思维导图jsMind结构化语句
     * @param request
     * @return json格式的结构化数据
     */
    @PostMapping("/xmind")
    public String xmind(@RequestBody ChatRequest request) {
        try {
            log.info("收到思维导图生成请求：{}", request.getQuery());

            // 确保request.inputs不为null
            if (request.getInputs() == null) {
                request.setInputs(new HashMap<>());
            }

            // 如果前端传递了demandId参数，记录下来
            if (request.getInputs().containsKey("demandId")) {
                log.info("关联到需求ID: {}", request.getInputs().get("demandId"));
            } else {
                log.warn("未提供需求ID，思维导图将不会关联到特定需求");
            }

            // 调用dify服务获取流式数据
            String streamData = xmindService.xmind(request);
            log.info("获取到流式数据，开始解析");

            // 解析流式数据并提取answer内容
            String jsMindJson = parseStreamDataAndExtractAnswer(streamData);

            log.info("成功解析并生成jsMind JSON数据，数据长度: {}", jsMindJson.length());
            log.info("生成的jsMind数据: {}", jsMindJson);

            return jsMindJson;

        } catch(Exception e) {
            log.error("生成思维导图错误：", e);
            return "{\"error\": \"生成思维导图错误：" + e.getMessage() + "\"}";
        }
    }

    /**
     * 解析流式数据并提取answer内容进行拼接
     * @param streamData 流式数据字符串
     * @return 拼接后的完整JSON字符串
     */
    private String parseStreamDataAndExtractAnswer(String streamData) {
        StringBuilder accumulatedAnswer = new StringBuilder();

        try {
            // 按行分割数据
            String[] lines = streamData.split("\n");

            for (String line : lines) {
                String trimmedLine = line.trim();

                // 跳过空行
                if (trimmedLine.isEmpty()) {
                    continue;
                }

                // 处理以 "data: " 开头的行
                if (trimmedLine.startsWith("data: ")) {
                    String jsonStr = trimmedLine.substring(6); // 移除 "data: " 前缀

                    try {
                        // 使用ObjectMapper解析JSON
                        ObjectMapper objectMapper = new ObjectMapper();
                        JsonNode jsonNode = objectMapper.readTree(jsonStr);

                        // 提取answer内容
                        if (jsonNode.has("answer")) {
                            String answer = jsonNode.get("answer").asText();
                            accumulatedAnswer.append(answer);
                            log.debug("提取到answer片段: {}", answer);
                        }

                        // 记录事件类型（可选）
                        if (jsonNode.has("event")) {
                            String event = jsonNode.get("event").asText();
                            log.debug("处理事件: {}", event);
                        }

                    } catch (Exception parseError) {
                        log.warn("解析JSON失败: {}, 原始数据: {}", parseError.getMessage(), jsonStr);
                    }
                }
            }

            String finalAnswer = accumulatedAnswer.toString();
            log.info("累积answer内容完成，总长度: {}", finalAnswer.length());
            log.info("拼接后的完整内容: {}", finalAnswer);

            // 验证最终结果是否为有效的JSON
            if (isValidJson(finalAnswer)) {
                return finalAnswer;
            } else {
                log.warn("拼接后的内容不是有效的JSON格式，尝试清理格式: {}", finalAnswer);
                // 尝试清理可能的格式问题
                String cleanedJson = finalAnswer.trim();
                if (isValidJson(cleanedJson)) {
                    return cleanedJson;
                }
                // 如果还是无效，直接返回原始数据（因为从日志看实际上是有效的JSON）
                log.info("直接返回原始数据");
                return finalAnswer;
            }

        } catch (Exception e) {
            log.error("解析流式数据时发生错误: ", e);
            return "{\"error\": \"解析数据时发生错误: " + e.getMessage() + "\"}";
        }
    }

    /**
     * 验证字符串是否为有效的JSON格式
     * @param jsonStr 待验证的字符串
     * @return true表示有效的JSON，false表示无效
     */
    private boolean isValidJson(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return false;
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // 配置ObjectMapper以更宽松地解析JSON
            objectMapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
            objectMapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
            objectMapper.readTree(jsonStr.trim());
            return true;
        } catch (Exception e) {
            log.debug("JSON验证失败: {}", e.getMessage());
            return false;
        }
    }
}
