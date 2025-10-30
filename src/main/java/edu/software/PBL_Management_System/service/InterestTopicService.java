package edu.software.PBL_Management_System.service;

import edu.software.PBL_Management_System.dto.ChatRequest;


public interface InterestTopicService {
    /**
     * 向Dify发送信息，获取划分的兴趣点
     * @param request
     * @return String Dify返回的json格式数据
     */
    String interestTopic(ChatRequest request);
}
