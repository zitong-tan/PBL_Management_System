package edu.software.PBL_Management_System.mapper;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface InterestTopicMapper {
    /**
     * 查询需求表中的所有标题
     * @return 标题列表
     */
    List<String> selectAllTitles();
}