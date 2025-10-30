package edu.software.PBL_Management_System.service;

import edu.software.PBL_Management_System.dto.ChatRequest;
import org.springframework.stereotype.Service;

@Service
public interface XmindService {
    /**
     * 向Dify发送信息，获取json格式数据
     * @param request
     * @return String Dify返回的json格式数据
     */
    String xmind(ChatRequest request);
}
