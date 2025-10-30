package edu.software.PBL_Management_System.service;

import edu.software.PBL_Management_System.dto.ChatRequest;
import org.springframework.stereotype.Service;


public interface ChildRequirmentsService {
    /**
     * 向Dify发送信息，获取划分的子需求
     * @param request
     * @return String Dify返回的json格式数据
     */
    String childRequirements(ChatRequest request);
}
