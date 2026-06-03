package com.gt.base.learn.mapper;

import com.gt.base.learn.model.FeeRule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 收费规则数据访问层接口
 * 
 * 使用 MyBatis 框架，提供对 fee_rule 表的操作
 * 
 * 对应的 XML 映射文件：resources/mapper/FeeRuleMapper.xml
 */
@Mapper
public interface FeeRuleMapper {
    
    /**
     * 更新收费规则
     * 
     * @param rule 收费规则对象，包含需要更新的字段
     * @return 影响的行数（1表示成功）
     */
    int update(FeeRule rule);
    
    /**
     * 根据ID查询收费规则
     * 
     * @param id 规则ID
     * @return 收费规则对象，不存在返回 null
     */
    FeeRule findById(Integer id);
    
    /**
     * 查询所有收费规则
     * 按开始时间排序
     * 
     * @return 收费规则列表
     */
    List<FeeRule> findAll();
}
