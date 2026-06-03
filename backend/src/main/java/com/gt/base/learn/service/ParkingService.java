package com.gt.base.learn.service;

import com.gt.base.learn.mapper.ParkingRecordMapper;
import com.gt.base.learn.model.ParkingRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车业务服务
 * 处理车辆进场、出场等核心业务逻辑
 * 
 * 主要功能：
 * 1. 车辆进场登记（识别车牌 + 创建记录）
 * 2. 车辆出场处理（计算费用 + 更新记录）
 * 3. 查询停车记录
 * 4. 统计停车数据
 */
@Service
public class ParkingService {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(ParkingService.class);

    /** 停车记录数据访问层 */
    @Autowired
    private ParkingRecordMapper parkingRecordMapper;

    /** 车牌识别服务 */
    @Autowired
    private PlateRecognitionService plateRecognitionService;

    /** 收费计算服务 */
    @Autowired
    private FeeService feeService;

    /**
     * 车辆进场处理
     * 
     * 处理流程：
     * 1. 调用 OCR 服务识别车牌号码
     * 2. 检查该车辆是否已在场内（防止重复进场）
     * 3. 创建停车记录并保存到数据库
     * 
     * @param image 车牌图片文件
     * @return 处理结果 Map，包含 success、message、plateNumber 等信息
     */
    public Map<String, Object> vehicleEntry(MultipartFile image) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 第一步：识别车牌号码
            logger.info("开始处理车辆进场，识别车牌...");
            String plateNumber = plateRecognitionService.recognizePlate(image);

            // 检查识别结果
            if (plateNumber == null || plateNumber.isEmpty()) {
                logger.warn("车牌识别失败");
                result.put("success", false);
                result.put("message", "无法识别车牌，请上传更清晰的图片");
                return result;
            }
            logger.info("车牌识别成功: {}", plateNumber);

            // 第二步：检查车辆是否已在场内
            ParkingRecord existing = parkingRecordMapper.findByPlateNumberAndStatus(plateNumber, "PARKED");
            if (existing != null) {
                logger.warn("车辆已在场内: {}, 进场时间: {}", plateNumber, existing.getEntryTime());
                result.put("success", false);
                result.put("message", "该车辆已在场内，进场时间: " + existing.getEntryTime());
                return result;
            }

            // 第三步：创建停车记录
            ParkingRecord record = new ParkingRecord();
            record.setPlateNumber(plateNumber);
            record.setEntryTime(LocalDateTime.now());
            record.setEntryImage(image.getOriginalFilename());
            record.setStatus("PARKED"); // 状态：PARKED-在场, PAID-已缴费, EXITED-已出场

            // 保存到数据库
            parkingRecordMapper.insert(record);
            logger.info("停车记录已保存，记录ID: {}", record.getId());

            // 返回成功结果
            result.put("success", true);
            result.put("message", "车辆进场成功");
            result.put("plateNumber", plateNumber);
            result.put("entryTime", record.getEntryTime());
            result.put("recordId", record.getId());

        } catch (Exception e) {
            logger.error("车辆进场处理失败", e);
            result.put("success", false);
            result.put("message", "处理失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 车辆出场处理
     * 
     * 处理流程：
     * 1. 如果提供了图片，先识别车牌
     * 2. 查找该车辆的进场记录
     * 3. 计算停车时长和费用
     * 4. 更新记录状态为已缴费
     * 
     * @param image 车牌图片文件（可选）
     * @param plateNumber 车牌号码（可直接提供或通过图片识别）
     * @return 处理结果 Map，包含 success、message、fee、duration 等信息
     */
    public Map<String, Object> vehicleExit(MultipartFile image, String plateNumber) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 第一步：如果提供了图片，尝试识别车牌
            if (image != null && !image.isEmpty()) {
                logger.info("识别出场车辆车牌...");
                String recognized = plateRecognitionService.recognizePlate(image);
                if (recognized != null && !recognized.isEmpty()) {
                    plateNumber = recognized;
                    logger.info("出场车牌识别结果: {}", plateNumber);
                }
            }

            // 检查车牌号是否有效
            if (plateNumber == null || plateNumber.isEmpty()) {
                logger.warn("未提供有效的车牌号");
                result.put("success", false);
                result.put("message", "请提供车牌号或上传车牌图片");
                return result;
            }

            // 第二步：查找在场记录
            ParkingRecord record = parkingRecordMapper.findByPlateNumberAndStatus(plateNumber, "PARKED");
            if (record == null) {
                logger.warn("未找到车辆 {} 的进场记录", plateNumber);
                result.put("success", false);
                result.put("message", "未找到该车辆的进场记录");
                return result;
            }
            logger.info("找到进场记录: ID={}, 进场时间={}", record.getId(), record.getEntryTime());

            // 第三步：计算停车时长和费用
            LocalDateTime exitTime = LocalDateTime.now();
            long durationMinutes = ChronoUnit.MINUTES.between(record.getEntryTime(), exitTime);
            double fee = feeService.calculateFee(record.getEntryTime(), exitTime);

            logger.info("停车时长: {}分钟, 费用: {}元", durationMinutes, fee);

            // 第四步：更新记录
            record.setExitTime(exitTime);
            record.setDurationMinutes((int) durationMinutes);
            record.setFee(fee);
            record.setExitImage(image != null ? image.getOriginalFilename() : null);
            record.setStatus("PAID"); // 更新状态为已缴费

            parkingRecordMapper.update(record);
            logger.info("停车记录已更新");

            // 计算时长的可读格式
            long hours = durationMinutes / 60;
            long minutes = durationMinutes % 60;
            String durationStr = hours > 0 ? hours + "小时" + minutes + "分钟" : minutes + "分钟";

            // 返回成功结果
            result.put("success", true);
            result.put("message", "车辆出场成功");
            result.put("plateNumber", plateNumber);
            result.put("entryTime", record.getEntryTime());
            result.put("exitTime", exitTime);
            result.put("duration", durationStr);
            result.put("durationMinutes", durationMinutes);
            result.put("fee", fee);

        } catch (Exception e) {
            logger.error("车辆出场处理失败", e);
            result.put("success", false);
            result.put("message", "处理失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取所有停车记录
     * 
     * @return 停车记录列表，按进场时间倒序排列
     */
    public List<ParkingRecord> getAllRecords() {
        logger.info("查询所有停车记录");
        return parkingRecordMapper.findAll();
    }

    /**
     * 根据 ID 获取停车记录
     * 
     * @param id 记录ID
     * @return 停车记录
     */
    public ParkingRecord getRecordById(Integer id) {
        logger.info("查询停车记录: id={}", id);
        return parkingRecordMapper.findById(id);
    }

    /**
     * 根据车牌号搜索停车记录
     * 
     * @param plateNumber 车牌号码
     * @return 该车牌的所有停车记录
     */
    public List<ParkingRecord> searchByPlateNumber(String plateNumber) {
        logger.info("搜索车牌号: {}", plateNumber);
        return parkingRecordMapper.findByPlateNumber(plateNumber);
    }

    /**
     * 获取当前在场车辆列表
     * 
     * @return 状态为 PARKED 的记录列表
     */
    public List<ParkingRecord> getParkedVehicles() {
        logger.info("查询在场车辆");
        return parkingRecordMapper.findByStatus("PARKED");
    }

    /**
     * 获取统计数据
     * 
     * 统计内容包括：
     * - parkedCount: 当前在场车辆数
     * - todayIncome: 今日收入
     * - totalIncome: 总收入
     * - totalRecords: 总记录数
     * 
     * @return 统计数据 Map
     */
    public Map<String, Object> getStatistics() {
        logger.info("获取统计数据");
        Map<String, Object> stats = new HashMap<>();

        // 获取所有记录
        List<ParkingRecord> allRecords = parkingRecordMapper.findAll();
        // 获取在场车辆
        List<ParkingRecord> parkedVehicles = parkingRecordMapper.findByStatus("PARKED");

        // 计算今日收入
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        double todayIncome = allRecords.stream()
                .filter(r -> r.getExitTime() != null && r.getExitTime().isAfter(todayStart))
                .mapToDouble(r -> r.getFee() != null ? r.getFee() : 0)
                .sum();

        // 计算总收入
        double totalIncome = allRecords.stream()
                .filter(r -> r.getFee() != null)
                .mapToDouble(ParkingRecord::getFee)
                .sum();

        // 组装统计数据
        stats.put("parkedCount", parkedVehicles.size());
        stats.put("todayIncome", Math.round(todayIncome * 100.0) / 100.0);
        stats.put("totalIncome", Math.round(totalIncome * 100.0) / 100.0);
        stats.put("totalRecords", allRecords.size());

        logger.info("统计数据: 在场={}, 今日收入={}, 总收入={}", 
                parkedVehicles.size(), todayIncome, totalIncome);

        return stats;
    }
}
