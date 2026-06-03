package com.gt.base.learn.controller;

import com.gt.base.learn.model.FeeRule;
import com.gt.base.learn.service.FeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收费规则控制器
 * 提供收费规则的查询和修改接口
 * 
 * 接口列表：
 * - GET  /api/fee/rules     获取所有收费规则
 * - PUT  /api/fee/rules     更新收费规则
 */
@RestController
@RequestMapping("/api/fee")
public class FeeController {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(FeeController.class);

    /** 收费计算服务 */
    @Autowired
    private FeeService feeService;

    /**
     * 获取所有收费规则
     * 
     * @return 收费规则列表
     * 
     * 请求示例：
     * GET /api/fee/rules
     * 
     * 响应示例：
     * [
     *   {
     *     "id": 1,
     *     "startHour": 8,
     *     "endHour": 20,
     *     "feePerHour": 5.0,
     *     "description": "白天时段 (08:00-20:00)"
     *   },
     *   {
     *     "id": 2,
     *     "startHour": 20,
     *     "endHour": 8,
     *     "feePerHour": 3.0,
     *     "description": "夜间时段 (20:00-08:00)"
     *   }
     * ]
     */
    @GetMapping("/rules")
    public List<FeeRule> getAllRules() {
        logger.info("获取所有收费规则");
        List<FeeRule> rules = feeService.getAllRules();
        logger.info("查询到 {} 条收费规则", rules.size());
        return rules;
    }

    /**
     * 更新收费规则
     * 
     * @param rule 收费规则对象，包含 id、startHour、endHour、feePerHour、description
     * @return 更新后的收费规则
     * 
     * 请求示例：
     * PUT /api/fee/rules
     * Content-Type: application/json
     * Body:
     * {
     *   "id": 1,
     *   "startHour": 8,
     *   "endHour": 20,
     *   "feePerHour": 6.0,
     *   "description": "白天时段 (08:00-20:00)"
     * }
     */
    @PutMapping("/rules")
    public FeeRule updateRule(@RequestBody FeeRule rule) {
        logger.info("更新收费规则: id={}, 费率={}元/小时", rule.getId(), rule.getFeePerHour());
        FeeRule updated = feeService.updateRule(rule);
        logger.info("收费规则更新成功");
        return updated;
    }
}
