package edu.software.PBL_Management_System.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.io.Serializable;

// 需求对应的思维导图和需求描述DTO
@Data
public class DemandXmindDTO implements Serializable{

    //主键
    private Integer id;

    //外键，指向对应的需求id
    private Long demandId;

    //需求描述（AI生成）
    private String description;

    //思维导图（AI生成）
    private String mindmap;

    //创建时间
    private LocalDateTime createdAt;

    //更新时间
    private LocalDateTime updatedAt;


}
