package com.gt.base.learn.model;

import lombok.Data;

/**
 * 收费规则实体类
 * 
 * 对应数据库表：fee_rule
 * 用于定义不同时段的停车收费标准
 * 
 * 收费规则说明：
 * - 系统支持分时段计费，可设置白天和夜间不同费率
 * - startHour 和 endHour 定义时段范围
 * - 当 startHour < endHour 时，表示正常时段（如 8-20 表示白天）
 * - 当 startHour > endHour 时，表示跨午夜时段（如 20-8 表示夜间）
 * 
 * 示例：
 * - 白天规则：startHour=8, endHour=20, feePerHour=5.0
 * - 夜间规则：startHour=20, endHour=8, feePerHour=3.0
 */
@Data
public class FeeRule {
    
    /** 规则ID，主键 */
    private Integer id;
    
    /** 
     * 时段开始小时（0-23）
     * 例如：8 表示 08:00
     */
    private Integer startHour;
    
    /** 
     * 时段结束小时（0-23）
     * 例如：20 表示 20:00
     */
    private Integer endHour;
    
    /** 
     * 每小时费率（单位：元）
     * 例如：5.0 表示每小时5元
     */
    private Double feePerHour;
    
    /** 
     * 规则描述
     * 例如："白天时段 (08:00-20:00)"
     */
    private String description;
}
