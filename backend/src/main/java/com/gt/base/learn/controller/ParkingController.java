package com.gt.base.learn.controller;

import com.gt.base.learn.model.ParkingRecord;
import com.gt.base.learn.service.ParkingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 停车业务控制器
 * 提供车辆进场、出场、查询等 RESTful API 接口
 * 
 * 接口列表：
 * - POST /api/parking/entry    车辆进场
 * - POST /api/parking/exit     车辆出场
 * - GET  /api/parking/records  查询所有记录
 * - GET  /api/parking/record/{id} 查询单条记录
 * - GET  /api/parking/search   搜索车牌
 * - GET  /api/parking/parked   查询在场车辆
 * - GET  /api/parking/stats    获取统计数据
 */
@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(ParkingController.class);

    /** 停车业务服务 */
    @Autowired
    private ParkingService parkingService;

    /**
     * 车辆进场接口
     * 
     * 功能：上传车牌图片，系统自动识别车牌并记录进场
     * 
     * @param image 车牌图片文件
     * @return 处理结果，包含 success、message、plateNumber、entryTime 等
     * 
     * 请求示例：
     * POST /api/parking/entry
     * Content-Type: multipart/form-data
     * Body: image=车牌图片文件
     */
    @PostMapping("/entry")
    public Map<String, Object> vehicleEntry(@RequestParam("image") MultipartFile image) {
        logger.info("收到车辆进场请求，文件名: {}", image.getOriginalFilename());
        Map<String, Object> result = parkingService.vehicleEntry(image);
        logger.info("车辆进场处理结果: {}", result.get("message"));
        return result;
    }

    /**
     * 车辆出场接口
     * 
     * 功能：处理车辆出场，计算停车费用
     * 支持两种方式：
     * 1. 直接提供车牌号码
     * 2. 上传车牌图片自动识别
     * 
     * @param image 车牌图片文件（可选）
     * @param plateNumber 车牌号码（可选）
     * @return 处理结果，包含 success、message、fee、duration 等
     * 
     * 请求示例：
     * POST /api/parking/exit?plateNumber=京A12345
     * 或
     * POST /api/parking/exit
     * Content-Type: multipart/form-data
     * Body: image=车牌图片文件
     */
    @PostMapping("/exit")
    public Map<String, Object> vehicleExit(
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "plateNumber", required = false) String plateNumber) {
        logger.info("收到车辆出场请求，车牌号: {}", plateNumber);
        Map<String, Object> result = parkingService.vehicleExit(image, plateNumber);
        logger.info("车辆出场处理结果: {}", result.get("message"));
        return result;
    }

    /**
     * 查询所有停车记录
     * 
     * @return 停车记录列表，按进场时间倒序排列
     * 
     * 请求示例：
     * GET /api/parking/records
     */
    @GetMapping("/records")
    public List<ParkingRecord> getAllRecords() {
        logger.info("查询所有停车记录");
        List<ParkingRecord> records = parkingService.getAllRecords();
        logger.info("查询到 {} 条记录", records.size());
        return records;
    }

    /**
     * 根据 ID 查询单条停车记录
     * 
     * @param id 记录ID
     * @return 停车记录对象
     * 
     * 请求示例：
     * GET /api/parking/record/1
     */
    @GetMapping("/record/{id}")
    public ParkingRecord getRecordById(@PathVariable Integer id) {
        logger.info("查询停车记录，ID: {}", id);
        return parkingService.getRecordById(id);
    }

    /**
     * 搜索车牌号
     * 
     * @param plateNumber 车牌号码（支持模糊匹配）
     * @return 匹配的停车记录列表
     * 
     * 请求示例：
     * GET /api/parking/search?plateNumber=京A
     */
    @GetMapping("/search")
    public List<ParkingRecord> searchByPlateNumber(@RequestParam String plateNumber) {
        logger.info("搜索车牌号: {}", plateNumber);
        List<ParkingRecord> records = parkingService.searchByPlateNumber(plateNumber);
        logger.info("搜索到 {} 条记录", records.size());
        return records;
    }

    /**
     * 查询当前在场车辆
     * 
     * @return 状态为 PARKED 的记录列表
     * 
     * 请求示例：
     * GET /api/parking/parked
     */
    @GetMapping("/parked")
    public List<ParkingRecord> getParkedVehicles() {
        logger.info("查询在场车辆");
        List<ParkingRecord> parked = parkingService.getParkedVehicles();
        logger.info("当前在场 {} 辆车", parked.size());
        return parked;
    }

    /**
     * 获取统计数据
     * 
     * @return 统计数据 Map，包含：
     *   - parkedCount: 当前在场车辆数
     *   - todayIncome: 今日收入
     *   - totalIncome: 总收入
     *   - totalRecords: 总记录数
     * 
     * 请求示例：
     * GET /api/parking/stats
     */
    @GetMapping("/stats")
    public Map<String, Object> getStatistics() {
        logger.info("获取统计数据");
        return parkingService.getStatistics();
    }
}
