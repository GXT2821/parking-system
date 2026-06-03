package com.gt.base.learn.service;

import com.gt.base.learn.mapper.FeeRuleMapper;
import com.gt.base.learn.model.FeeRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 收费计算服务
 * 负责根据停车时长和收费规则计算停车费用
 * 
 * 收费规则说明：
 * 1. 支持分时段计费（白天/夜间不同费率）
 * 2. 不足 1 小时按 1 小时计算
 * 3. 费用精确到分（小数点后两位）
 */
@Service
public class FeeService {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(FeeService.class);

    /** 收费规则数据访问层 */
    @Autowired
    private FeeRuleMapper feeRuleMapper;

    /**
     * 计算停车费用
     * 按小时分段计算，不同时间段可能有不同的费率
     * 
     * @param entryTime 进场时间
     * @param exitTime 出场时间
     * @return 停车费用（单位：元）
     */
    public double calculateFee(LocalDateTime entryTime, LocalDateTime exitTime) {
        // 参数校验
        if (entryTime == null || exitTime == null) {
            logger.warn("进场时间或出场时间为空，无法计算费用");
            return 0;
        }

        // 获取所有收费规则
        List<FeeRule> rules = feeRuleMapper.findAll();

        // 如果没有配置规则，使用默认费率：5元/小时
        if (rules.isEmpty()) {
            logger.info("未找到收费规则，使用默认费率 5元/小时");
            long minutes = ChronoUnit.MINUTES.between(entryTime, exitTime);
            // 不足 1 小时按 1 小时计算
            long hours = (minutes + 59) / 60;
            return hours * 5.0;
        }

        // 按小时分段计算费用
        double totalFee = 0;
        LocalDateTime current = entryTime;

        logger.info("开始计算费用: 进场={}, 出场={}", entryTime, exitTime);

        while (current.isBefore(exitTime)) {
            // 获取当前小时对应的费率
            int hour = current.getHour();
            double feePerHour = getFeeForHour(rules, hour);

            // 计算到下一个整点的时间
            LocalDateTime nextHour = current.withMinute(0).withSecond(0).plusHours(1);
            // 如果下一个整点超过了出场时间，就用出场时间
            if (nextHour.isAfter(exitTime)) {
                nextHour = exitTime;
            }

            // 计算当前时间段的分钟数
            long minutes = ChronoUnit.MINUTES.between(current, nextHour);
            if (minutes > 0) {
                // 按比例计算当前时间段的费用
                // 例如：费率 5元/小时，当前段 30 分钟，则费用 = 5 * 30/60 = 2.5 元
                double segmentFee = feePerHour * minutes / 60.0;
                totalFee += segmentFee;
                logger.debug("时间段 {}-{}: {}分钟, 费率={}元/小时, 费用={}元",
                        current.toLocalTime(), nextHour.toLocalTime(), minutes, feePerHour, segmentFee);
            }

            // 移动到下一个时间段
            current = nextHour;
        }

        // 向上取整到分（小数点后两位）
        totalFee = Math.ceil(totalFee * 100) / 100;
        logger.info("计算完成，总费用: {}元", totalFee);

        return totalFee;
    }

    /**
     * 获取指定小时的费率
     * 支持跨午夜的时段，如 20:00 - 08:00
     * 
     * @param rules 收费规则列表
     * @param hour 小时数（0-23）
     * @return 该小时的费率（元/小时）
     */
    private double getFeeForHour(List<FeeRule> rules, int hour) {
        for (FeeRule rule : rules) {
            int start = rule.getStartHour();
            int end = rule.getEndHour();

            if (start < end) {
                // 正常时段，如 8-20（白天）
                if (hour >= start && hour < end) {
                    logger.debug("小时 {} 匹配规则: {}-{}, 费率={}", hour, start, end, rule.getFeePerHour());
                    return rule.getFeePerHour();
                }
            } else {
                // 跨午夜时段，如 20-8（夜间）
                // 包含 20, 21, 22, 23, 0, 1, 2, 3, 4, 5, 6, 7 点
                if (hour >= start || hour < end) {
                    logger.debug("小时 {} 匹配规则: {}-{}, 费率={}", hour, start, end, rule.getFeePerHour());
                    return rule.getFeePerHour();
                }
            }
        }

        // 未匹配到任何规则，返回默认费率
        logger.warn("小时 {} 未匹配到收费规则，使用默认费率 5.0", hour);
        return 5.0;
    }

    /**
     * 获取所有收费规则
     * 
     * @return 收费规则列表
     */
    public List<FeeRule> getAllRules() {
        logger.info("获取所有收费规则");
        return feeRuleMapper.findAll();
    }

    /**
     * 更新收费规则
     * 
     * @param rule 更新后的规则对象
     * @return 更新后的规则
     */
    public FeeRule updateRule(FeeRule rule) {
        logger.info("更新收费规则: id={}, 费率={}元/小时", rule.getId(), rule.getFeePerHour());
        feeRuleMapper.update(rule);
        return feeRuleMapper.findById(rule.getId());
    }
}
