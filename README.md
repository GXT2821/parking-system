# 车牌识别系统

[English](./README_EN.md) | 中文

基于Spring Boot + Vue3 + PaddleOCR的智能车牌识别停车管理系统。

## 项目结构
```
opencode-demo/
├── backend/                # 后端服务（Spring Boot）
├── frontend/               # 前端应用（Vue3 + Vite）
├── ocr-service/            # 车牌OCR服务（Python + PaddleOCR）
├── parking.db              # SQLite数据库
├── logs/                   # 应用日志
├── .env.example            # 环境变量配置示例
└── README.md               # 项目说明文档
```

## 技术栈

### 前端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.4+ | 渐进式JavaScript框架 |
| TypeScript | 5.3+ | JavaScript超集，提供类型检查 |
| Vite | 5.0+ | 下一代前端构建工具 |
| Vue Router | 4.2+ | Vue.js官方路由管理器 |
| vue-i18n | 9.0+ | 国际化插件 |

### 后端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.x | Java企业级应用框架 |
| MyBatis | 3.x | SQL映射框架 |
| SQLite | 3.x | 轻量级嵌入式数据库 |
| Maven | 3.x | 项目构建管理工具 |
| JDK | 17+ | Java开发工具包 |

### OCR服务技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Python | 3.10+ | 编程语言 |
| PaddleOCR | 2.9.1 | 百度开源OCR引擎 |
| PaddlePaddle | 2.6.2 | 百度深度学习框架 |
| FastAPI | 0.104+ | 现代Python Web框架 |
| OpenCV | 4.8+ | 计算机视觉库 |
| Uvicorn | 0.24+ | ASGI服务器 |
| Docker | 26.x | 容器化平台 |

## 功能特性

### 前端功能
- 车辆进场：上传车牌图片，自动识别并登记进场
- 车辆出场：上传车牌图片或手动输入车牌号，计算费用并出场
- 停车记录：查看所有停车记录
- 收费规则：查看和管理收费标准
- 中英文切换：支持中英文界面切换

### 后端功能
- RESTful API接口
- 停车记录管理
- 费用计算
- 车牌识别结果处理

### OCR服务功能
- 车牌区域定位（基于HSV颜色检测）
- 车牌颜色识别（蓝牌/黄牌/绿牌/白牌/黑牌）
- 字体颜色验证（背景色与字体颜色匹配）
- 图像预处理（去噪、增强对比度）
- 车牌格式评分机制
- 干扰字符过滤

> 📖 **OCR服务详细文档**: 请参考 [ocr-service/README.md](./ocr-service/README.md)

## OCR服务详细介绍

### 概述

OCR服务是车牌识别系统的核心组件，基于PaddleOCR深度学习引擎，提供高精度的车牌识别能力。

### 核心特性

#### 1. 智能车牌区域定位
- 基于HSV颜色空间检测车牌区域
- 支持多种车牌颜色：蓝牌、黄牌、绿牌、白牌、黑牌
- 通过宽高比（1.5:1 ~ 6:1）过滤非车牌区域
- 自动裁剪车牌区域，去除车标、型号等噪音

#### 2. 颜色验证机制
- 验证车牌背景色与字体颜色的合法组合
- 蓝牌：蓝底白字
- 黄牌：黄底黑字
- 绿牌：绿底白字
- 白牌：白底黑字
- 黑牌：黑底白字

#### 3. 图像预处理
- 非局部均值去噪（保留边缘的同时去噪）
- 高斯模糊去噪
- CLAHE对比度增强
- 小图像自动放大（最小300像素）

#### 4. 结果优化
- 车牌格式评分机制
- 置信度过滤（>0.4）
- 清洗干扰字符（中间点、空格等）

### 识别流程

```
输入图片
    ↓
颜色区域检测（HSV）
    ↓
宽高比过滤（1.5~6.0）
    ↓
字体颜色验证
    ↓
裁剪车牌区域
    ↓
图像预处理（去噪、增强）
    ↓
PaddleOCR识别
    ↓
格式评分筛选
    ↓
输出结果
```

### API接口

#### 识别车牌
```
POST /ocr/plate
Content-Type: multipart/form-data

参数：
- file: 车牌图片文件

返回：
{
  "plate": "浙F77777",
  "color": "blue",
  "color_name": "蓝牌"
}
```

#### 健康检查
```
GET /health

返回：
{
  "status": "ok"
}
```

### 部署方式

#### 方式一：本地启动（开发环境）
```bash
cd ocr-service
pip install -r requirements.txt
python app.py
```

#### 方式二：Docker部署（推荐）
```bash
cd ocr-service
docker compose up -d --build
```

#### 方式三：远程服务器部署
```bash
cd ocr-service
# 配置upload.py中的服务器信息
python upload.py
# 远程构建启动
ssh user@server "cd /opt/ocr-service && docker compose up -d --build"
```

### 测试示例

```bash
# 使用curl测试
curl -X POST http://localhost:8501/ocr/plate \
  -F "file=@license_plate.jpg"

# 使用Python测试
import requests
url = "http://localhost:8501/ocr/plate"
files = {"file": open("license_plate.jpg", "rb")}
response = requests.post(url, files=files)
print(response.json())
```

## 车牌颜色规则

| 车牌类型 | 背景色 | 字体颜色 | 用途 |
|---------|-------|---------|------|
| 蓝牌 | 蓝色 | 白色 | 普通小型车 |
| 黄牌 | 黄色 | 黑色 | 大型车、教练车 |
| 绿牌 | 绿色 | 白色 | 新能源车 |
| 白牌 | 白色 | 黑色 | 军牌、警牌 |
| 黑牌 | 黑色 | 白色 | 外资、领事馆 |

## 环境要求

### 开发环境
- **JDK**: 17 或更高版本
- **Maven**: 3.8+
- **Node.js**: 18+ (推荐20+)
- **npm**: 9+ 或 **pnpm**: 8+
- **Python**: 3.10+
- **pip**: 22+
- **Docker**: 24+ (可选，用于部署OCR服务)

### 生产环境
- **操作系统**: Linux (推荐Ubuntu 22.04/CentOS 8+)
- **内存**: 4GB+ (OCR服务需要较多内存)
- **磁盘**: 10GB+
- **网络**: 需要能访问外网下载依赖

## 配置说明

### 环境变量配置

复制 `.env.example` 为 `.env` 并填写实际配置：

```bash
cp .env.example .env
```

配置项说明：
- `OCR_SERVER_HOST` - OCR服务IP地址
- `OCR_SERVER_PORT` - OCR服务端口（默认8501）

### 后端配置

后端服务通过 `application.yml` 读取环境变量：

```yaml
ocr:
  service:
    url: http://${OCR_SERVER_HOST:localhost}:${OCR_SERVER_PORT:8501}
```

## API接口

### 后端API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/parking/entry` | POST | 车辆进场登记 |
| `/api/parking/exit` | POST | 车辆出场处理 |
| `/api/parking/records` | GET | 获取停车记录 |
| `/api/fee/rules` | GET | 获取收费规则 |
| `/api/fee/rules` | POST | 更新收费规则 |

### OCR服务API

```
POST http://${OCR_SERVER_HOST}:${OCR_SERVER_PORT}/ocr/plate
Content-Type: multipart/form-data
参数：file - 车牌图片

返回：
{
  "plate": "浙F77777",
  "color": "blue",
  "color_name": "蓝牌"
}
```

### 健康检查

```
GET http://${OCR_SERVER_HOST}:${OCR_SERVER_PORT}/health

返回：
{
  "status": "ok"
}
```

## 快速开始

### 1. 克隆项目

```bash
git clone https://gitee.com/gxt2821/parking-system.git
cd parking-system
```

### 2. 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 文件，填写OCR服务器地址
```

### 3. 启动OCR服务

```bash
cd ocr-service

# 安装Python依赖
pip install -r requirements.txt

# 启动服务
python app.py
```

或使用Docker部署：
```bash
cd ocr-service
docker compose up -d --build
```

### 4. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

### 5. 启动前端服务

```bash
cd frontend
npm install
npm run dev
```

### 6. 构建前端生产版本

```bash
cd frontend
npm run build
```

## 测试示例

### curl测试OCR服务

```bash
curl -X POST http://localhost:8501/ocr/plate \
  -F "file=@license_plate.jpg"
```

### Python测试

```python
import requests

url = "http://localhost:8501/ocr/plate"
files = {"file": open("license_plate.jpg", "rb")}
response = requests.post(url, files=files)
print(response.json())
```

### 测试后端API

```bash
# 车辆进场
curl -X POST http://localhost:8080/api/parking/entry \
  -F "image=@car_image.jpg"

# 获取停车记录
curl http://localhost:8080/api/parking/records
```

## 项目配置文件说明

| 文件 | 说明 |
|------|------|
| `backend/pom.xml` | Maven项目配置 |
| `backend/src/main/resources/application.yml` | Spring Boot主配置 |
| `frontend/package.json` | npm依赖配置 |
| `frontend/vite.config.ts` | Vite构建配置 |
| `ocr-service/requirements.txt` | Python依赖配置 |
| `ocr-service/Dockerfile` | Docker镜像构建 |
| `ocr-service/docker-compose.yml` | Docker编排配置 |
| `.env.example` | 环境变量配置示例 |

## 常见问题

**Q: 前端启动报端口占用？**
A: 修改 `frontend/vite.config.ts` 中的 `port` 配置。

**Q: OCR识别不准确？**
A: 确保图片清晰、光线充足，车牌区域明显。

**Q: 无法连接OCR服务？**
A: 检查 `.env` 中配置的服务器地址和端口是否正确，服务是否正常运行。

**Q: Maven构建失败？**
A: 确保JDK版本17+，并检查网络连接是否正常。

**Q: Docker构建失败？**
A: 确保Docker服务已启动，并检查网络连接是否能访问外网。

**Q: Python依赖安装失败？**
A: 尝试使用国内镜像源：`pip install -r requirements.txt -i https://mirrors.aliyun.com/pypi/simple/`

## 更新日志

### 2026-06-03
- 新增车牌颜色识别
- 新增字体颜色验证
- 优化车牌区域定位
- 改进噪音过滤
- 添加项目文档
- 隐藏敏感配置信息
- 完善技术栈说明和部署步骤
- 添加中英文版本切换
- 完善OCR服务详细介绍

### 2026-05-31
- 项目初始化
- 基础车牌识别功能
- 前后端开发完成
