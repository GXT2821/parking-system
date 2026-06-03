package com.gt.base.learn.model;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 停车记录实体类
 * 
 * 对应数据库表：parking_record
 * 用于记录车辆的进场、出场信息和费用
 * 
 * 字段说明：
 * - id: 记录唯一标识，自增主键
 * - plateNumber: 车牌号码，如"京A12345"
 * - entryTime: 车辆进场时间
 * - exitTime: 车辆出场时间，进场时为空
 * - entryImage: 进场时的车牌图片文件名
 * - exitImage: 出场时的车牌图片文件名
 * - durationMinutes: 停车时长（分钟），出场时计算
 * - fee: 停车费用（元），出场时计算
 * - status: 记录状态
 *   - PARKED: 车辆在场（已进场未出场）
 *   - PAID: 已缴费（已出场）
 *   - EXITED: 已出场（历史记录）
 */
@Data
public class ParkingRecord {
    
    /** 记录ID，自增主键 */
    private Integer id;
    
    /** 车牌号码 */
    private String plateNumber;
    
    /** 进场时间 */
    private LocalDateTime entryTime;
    
    /** 出场时间，车辆在场时为 null */
    private LocalDateTime exitTime;
    
    /** 进场车牌图片文件名 */
    private String entryImage;
    
    /** 出场车牌图片文件名 */
    private String exitImage;
    
    /** 停车时长（单位：分钟） */
    private Integer durationMinutes;
    
    /** 停车费用（单位：元） */
    private Double fee;
    
    /** 
     * 记录状态
     * PARKED: 在场，PAID: 已缴费，EXITED: 已出场 
     */
    private String status;
}
