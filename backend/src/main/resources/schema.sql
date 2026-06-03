-- ============================================================
-- 车牌识别停车场收费系统 - 数据库初始化脚本
-- 
-- 数据库类型：SQLite
-- 功能说明：
--   1. 创建停车记录表
--   2. 创建收费规则表
--   3. 插入默认收费规则
-- ============================================================

-- -----------------------------------------------------------
-- 停车记录表：存储车辆的进场、出场信息
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS parking_record (
    id INTEGER PRIMARY KEY AUTOINCREMENT,  -- 记录ID，自增主键
    plate_number TEXT NOT NULL,            -- 车牌号码，如"京A12345"
    entry_time DATETIME NOT NULL,          -- 进场时间
    exit_time DATETIME,                    -- 出场时间，车辆在场时为NULL
    entry_image TEXT,                      -- 进场车牌图片文件名
    exit_image TEXT,                       -- 出场车牌图片文件名
    duration_minutes INTEGER,              -- 停车时长（分钟）
    fee REAL,                              -- 停车费用（元）
    status TEXT DEFAULT 'PARKED'           -- 记录状态：PARKED-在场, PAID-已缴费, EXITED-已出场
);

-- -----------------------------------------------------------
-- 收费规则表：定义不同时段的收费标准
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS fee_rule (
    id INTEGER PRIMARY KEY AUTOINCREMENT,  -- 规则ID，自增主键
    start_hour INTEGER NOT NULL,           -- 时段开始小时（0-23）
    end_hour INTEGER NOT NULL,             -- 时段结束小时（0-23）
    fee_per_hour REAL NOT NULL,            -- 每小时费率（元）
    description TEXT                       -- 规则描述
);

-- -----------------------------------------------------------
-- 插入默认收费规则
-- 使用 INSERT OR IGNORE 避免重复插入
-- -----------------------------------------------------------
INSERT OR IGNORE INTO fee_rule (id, start_hour, end_hour, fee_per_hour, description) VALUES
(1, 8, 20, 5.0, '白天时段 (08:00-20:00)'),   -- 白天：8点到20点，5元/小时
(2, 20, 8, 3.0, '夜间时段 (20:00-08:00)');   -- 夜间：20点到次日8点，3元/小时
