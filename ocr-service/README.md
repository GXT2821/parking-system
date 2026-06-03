# 车牌OCR识别服务

基于PaddleOCR的车牌识别服务，支持车牌区域定位、颜色识别、噪音过滤。

## 功能特性

### 1. 车牌识别
- 支持中文车牌识别（省份简称 + 字母 + 5-6位字母数字）
- 支持蓝牌、黄牌、绿牌、白牌、黑牌

### 2. 车牌区域定位
- 基于HSV颜色空间检测车牌区域
- 通过宽高比（1.5:1 ~ 6:1）过滤非车牌区域
- 自动裁剪车牌区域，去除车标、型号等噪音

### 3. 颜色验证
- 验证车牌背景色与字体颜色的合法组合
- 蓝牌：蓝底白字
- 黄牌：黄底黑字
- 绿牌：绿底白字
- 白牌：白底黑字
- 黑牌：黑底白字

### 4. 图像预处理
- 非局部均值去噪
- 高斯模糊
- CLAHE对比度增强
- 小图像自动放大

### 5. 结果优化
- 车牌格式评分机制
- 置信度过滤（>0.4）
- 清洗干扰字符（中间点、空格等）

## API接口

### 识别车牌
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

### 健康检查
```
GET /health

返回：
{
  "status": "ok"
}
```

## 项目结构
```
ocr-service/
├── app.py              # 主程序
├── requirements.txt    # Python依赖
├── Dockerfile          # Docker构建文件
├── docker-compose.yml  # Docker Compose配置
└── README.md           # 说明文档
```

## 本地运行

### 安装依赖
```bash
pip install -r requirements.txt
```

### 启动服务
```bash
python app.py
```

服务启动后访问 http://localhost:8501

## Docker部署

### 构建并启动
```bash
docker compose up -d --build
```

### 查看日志
```bash
docker logs -f ocr-service-ocr-1
```

### 停止服务
```bash
docker compose down
```

## 远程服务器部署

### 部署步骤
```bash
# 1. 上传文件到服务器
scp -r ./* user@your-server:/opt/ocr-service/

# 2. 远程构建启动
ssh user@your-server "cd /opt/ocr-service && docker compose up -d --build"
```

### 服务状态
- 端口：8501
- 健康检查：http://your-server:8501/health

## 测试示例

### 使用curl测试
```bash
curl -X POST http://localhost:8501/ocr/plate \
  -F "file=@license_plate.jpg"
```

### 使用Python测试
```python
import requests

url = "http://localhost:8501/ocr/plate"
files = {"file": open("license_plate.jpg", "rb")}
response = requests.post(url, files=files)
print(response.json())
```

## 识别流程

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

## 常见问题

### Q: 识别不准确怎么办？
A: 检查图片质量，确保车牌清晰、光线充足。

### Q: 车牌颜色识别错误？
A: 可能是图片光线问题，HSV颜色范围可能需要调整。

### Q: 服务无法访问？
A: 检查端口是否开放，Docker容器是否正常运行。

## 技术栈

- **OCR引擎**: PaddleOCR 2.9.1
- **深度学习框架**: PaddlePaddle 2.6.2
- **Web框架**: FastAPI
- **图像处理**: OpenCV
- **容器化**: Docker

## 更新日志

### v2.0 (2026-06-03)
- 新增车牌颜色识别
- 新增字体颜色验证
- 优化车牌区域定位
- 改进噪音过滤

### v1.0 (2026-05-31)
- 基础车牌识别功能
- 图像预处理
- Docker部署支持
