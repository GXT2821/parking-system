package com.gt.base.learn.mapper;

import com.gt.base.learn.model.ParkingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 停车记录数据访问层接口
 * 
 * 使用 MyBatis 框架，提供对 parking_record 表的 CRUD 操作
 * 
 * 对应的 XML 映射文件：resources/mapper/ParkingRecordMapper.xml
 */
@Mapper
public interface ParkingRecordMapper {
    
    /**
     * 插入停车记录
     * 用于车辆进场时创建新记录
     * 
     * @param record 停车记录对象，包含车牌号、进场时间等
     * @return 影响的行数（1表示成功）
     */
    int insert(ParkingRecord record);
    
    /**
     * 更新停车记录
     * 用于车辆出场时更新出场时间、费用等信息
     * 
     * @param record 停车记录对象，包含需要更新的字段
     * @return 影响的行数（1表示成功）
     */
    int update(ParkingRecord record);
    
    /**
     * 根据ID查询停车记录
     * 
     * @param id 记录ID
     * @return 停车记录对象，不存在返回 null
     */
    ParkingRecord findById(Integer id);
    
    /**
     * 根据车牌号和状态查询停车记录
     * 主要用于查询车辆是否在场
     * 
     * @param plateNumber 车牌号码
     * @param status 记录状态（如 "PARKED"）
     * @return 匹配的停车记录，不存在返回 null
     */
    ParkingRecord findByPlateNumberAndStatus(@Param("plateNumber") String plateNumber, @Param("status") String status);
    
    /**
     * 查询所有停车记录
     * 按进场时间倒序排列（最新的在前）
     * 
     * @return 停车记录列表
     */
    List<ParkingRecord> findAll();
    
    /**
     * 根据车牌号查询停车记录
     * 返回该车牌的所有历史记录
     * 
     * @param plateNumber 车牌号码
     * @return 停车记录列表
     */
    List<ParkingRecord> findByPlateNumber(String plateNumber);
    
    /**
     * 根据状态查询停车记录
     * 
     * @param status 记录状态（如 "PARKED"、"PAID"）
     * @return 停车记录列表
     */
    List<ParkingRecord> findByStatus(String status);
}
