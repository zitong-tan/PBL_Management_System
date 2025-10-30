package edu.software.PBL_Management_System.mapper;

import edu.software.PBL_Management_System.dto.DemandXmindDTO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DemandXmindMapper {

    /**
     * 插入AI生成的需求描述和思维导图
     * @param demandXmindDTO 需求思维导图DTO对象
     * @return 影响的行数
     */
    int insertDemandXmind(DemandXmindDTO demandXmindDTO);
}
