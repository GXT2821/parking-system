# License Plate Recognition System

[中文](./README.md) | English

An intelligent license plate recognition parking management system based on Spring Boot + Vue3 + PaddleOCR.

## Project Structure
```
opencode-demo/
├── backend/                # Backend Service (Spring Boot)
├── frontend/               # Frontend Application (Vue3 + Vite)
├── ocr-service/            # License Plate OCR Service (Python + PaddleOCR)
├── parking.db              # SQLite Database
├── logs/                   # Application Logs
├── .env.example            # Environment Variables Example
└── README.md               # Project Documentation
```

## Tech Stack

### Frontend
| Technology | Version | Description |
|------------|---------|-------------|
| Vue.js | 3.4+ | Progressive JavaScript framework |
| TypeScript | 5.3+ | JavaScript superset with type checking |
| Vite | 5.0+ | Next-generation frontend build tool |
| Vue Router | 4.2+ | Official Vue.js router |
| vue-i18n | 9.0+ | Internationalization plugin |

### Backend
| Technology | Version | Description |
|------------|---------|-------------|
| Spring Boot | 3.x | Java enterprise application framework |
| MyBatis | 3.x | SQL mapping framework |
| SQLite | 3.x | Lightweight embedded database |
| Maven | 3.x | Project build management tool |
| JDK | 17+ | Java Development Kit |

### OCR Service
| Technology | Version | Description |
|------------|---------|-------------|
| Python | 3.10+ | Programming language |
| PaddleOCR | 2.9.1 | Baidu open-source OCR engine |
| PaddlePaddle | 2.6.2 | Baidu deep learning framework |
| FastAPI | 0.104+ | Modern Python web framework |
| OpenCV | 4.8+ | Computer vision library |
| Docker | 26.x | Containerization platform |

## Features

### Frontend Features
- Vehicle Entry: Upload license plate image, auto-recognize and register entry
- Vehicle Exit: Upload plate image or manually enter plate number, calculate fee and exit
- Parking Records: View all parking records
- Fee Rules: View and manage fee rules
- Chinese/English Switching: Support Chinese and English interface switching

### Backend Features
- RESTful API endpoints
- Parking record management
- Fee calculation
- License plate recognition result processing

### OCR Service Features
- License plate region detection (HSV color-based)
- License plate color recognition (Blue/Yellow/Green/White/Black)
- Font color verification (background and font color matching)
- Image preprocessing (denoising, contrast enhancement)
- License plate format scoring mechanism
- Noise character filtering

> 📖 **OCR Service Documentation**: See [ocr-service/README.md](./ocr-service/README.md) for details

## OCR Service Detailed Introduction

### Overview

The OCR service is the core component of the license plate recognition system, based on PaddleOCR deep learning engine, providing high-precision license plate recognition capabilities.

### Core Features

#### 1. Intelligent License Plate Region Detection
- HSV color space based license plate region detection
- Support multiple plate colors: Blue, Yellow, Green, White, Black
- Aspect ratio filtering (1.5:1 ~ 6:1) to exclude non-plate regions
- Auto-crop license plate region, remove car logos, model names and other noise

#### 2. Color Verification Mechanism
- Verify valid combinations of plate background and font colors
- Blue plate: Blue background with white text
- Yellow plate: Yellow background with black text
- Green plate: Green background with white text
- White plate: White background with black text
- Black plate: Black background with white text

#### 3. Image Preprocessing
- Non-local means denoising (preserve edges while denoising)
- Gaussian blur denoising
- CLAHE contrast enhancement
- Auto-resize small images (minimum 300 pixels)

#### 4. Result Optimization
- License plate format scoring mechanism
- Confidence filtering (>0.4)
- Clean noise characters (middle dots, spaces, etc.)

### Recognition Flow

```
Input Image
    ↓
Color Region Detection (HSV)
    ↓
Aspect Ratio Filtering (1.5~6.0)
    ↓
Font Color Verification
    ↓
Crop License Plate Region
    ↓
Image Preprocessing (Denoising, Enhancement)
    ↓
PaddleOCR Recognition
    ↓
Format Score Filtering
    ↓
Output Result
```

### API Endpoints

#### Recognize License Plate
```
POST /ocr/plate
Content-Type: multipart/form-data

Parameters:
- file: License plate image file

Response:
{
  "plate": "A12345",
  "color": "blue",
  "color_name": "Blue Plate"
}
```

#### Health Check
```
GET /health

Response:
{
  "status": "ok"
}
```

### Deployment Options

#### Option 1: Local Start (Development)
```bash
cd ocr-service
pip install -r requirements.txt
python app.py
```

#### Option 2: Docker Deployment (Recommended)
```bash
cd ocr-service
docker compose up -d --build
```

#### Option 3: Remote Server Deployment
```bash
cd ocr-service
# Configure server info in upload.py
python upload.py
# Remote build and start
ssh user@server "cd /opt/ocr-service && docker compose up -d --build"
```

### Test Examples

```bash
# Test with curl
curl -X POST http://localhost:8501/ocr/plate \
  -F "file=@license_plate.jpg"

# Test with Python
import requests
url = "http://localhost:8501/ocr/plate"
files = {"file": open("license_plate.jpg", "rb")}
response = requests.post(url, files=files)
print(response.json())
```

## License Plate Color Rules

| Plate Type | Background | Font Color | Usage |
|------------|------------|------------|-------|
| Blue | Blue | White | Regular passenger vehicles |
| Yellow | Yellow | Black | Large vehicles, training vehicles |
| Green | Green | White | New energy vehicles |
| White | White | Black | Military, police vehicles |
| Black | Black | White | Foreign vehicles, embassies |

## Environment Requirements

### Development Environment
- **JDK**: 17 or higher
- **Maven**: 3.8+
- **Node.js**: 18+ (recommended 20+)
- **npm**: 9+ or **pnpm**: 8+
- **Python**: 3.10+
- **Docker**: 24+ (optional, for OCR service deployment)

### Production Environment
- **OS**: Linux (recommended Ubuntu 22.04/CentOS 8+)
- **Memory**: 4GB+ (OCR service needs more memory)
- **Disk**: 10GB+
- **Network**: Required for downloading dependencies

## Configuration

### Environment Variables

Copy `.env.example` to `.env` and fill in the actual configuration:

```bash
cp .env.example .env
```

Configuration items:
- `OCR_SERVER_HOST` - OCR service IP address
- `OCR_SERVER_PORT` - OCR service port (default: 8501)

### Backend Configuration

Backend service reads environment variables through `application.yml`:

```yaml
ocr:
  service:
    url: http://${OCR_SERVER_HOST:localhost}:${OCR_SERVER_PORT:8501}
```

## Quick Start

### 1. Clone Project

```bash
git clone https://gitee.com/gxt2821/parking-system.git
cd parking-system
```

### 2. Configure Environment Variables

```bash
cp .env.example .env
# Edit .env file, fill in OCR server address
# If running OCR service locally, use localhost
```

### 3. Start OCR Service

```bash
cd ocr-service

# Install Python dependencies
pip install -r requirements.txt

# Start service
python app.py
```

Or use Docker deployment:
```bash
cd ocr-service
docker compose up -d --build
```

### 4. Start Backend Service

```bash
cd backend
mvn spring-boot:run
```

### 5. Start Frontend Service

```bash
cd frontend
npm install
npm run dev
```

### 6. Build Frontend for Production

```bash
cd frontend
npm run build
```

## Test Examples

### curl Test OCR Service

```bash
curl -X POST http://localhost:8501/ocr/plate \
  -F "file=@license_plate.jpg"
```

### Python Test

```python
import requests

url = "http://localhost:8501/ocr/plate"
files = {"file": open("license_plate.jpg", "rb")}
response = requests.post(url, files=files)
print(response.json())
```

### Test Backend API

```bash
# Vehicle entry
curl -X POST http://localhost:8080/api/parking/entry \
  -F "image=@car_image.jpg"

# Get parking records
curl http://localhost:8080/api/parking/records
```

## Configuration Files

| File | Description |
|------|-------------|
| `backend/pom.xml` | Maven project configuration |
| `backend/src/main/resources/application.yml` | Spring Boot main config |
| `frontend/package.json` | npm dependency configuration |
| `frontend/vite.config.ts` | Vite build configuration |
| `ocr-service/requirements.txt` | Python dependency configuration |
| `ocr-service/Dockerfile` | Docker image build |
| `ocr-service/docker-compose.yml` | Docker compose configuration |
| `.env.example` | Environment variables example |

## FAQ

**Q: Frontend startup reports port in use?**
A: Modify the `port` configuration in `frontend/vite.config.ts`.

**Q: OCR recognition is not accurate?**
A: Ensure the image is clear, well-lit, and the license plate region is prominent.

**Q: Cannot connect to OCR service?**
A: Check if the server address and port in `.env` are correct, and the service is running.

**Q: Maven build fails?**
A: Ensure JDK version is 17+ and network connection is normal.

**Q: Docker build fails?**
A: Ensure Docker service is started and network can access external resources.

**Q: Python dependency installation fails?**
A: Try using domestic mirror: `pip install -r requirements.txt -i https://mirrors.aliyun.com/pypi/simple/`

## Changelog

### 2026-06-03
- Added license plate color recognition
- Added font color verification
- Optimized license plate region detection
- Improved noise filtering
- Added project documentation
- Hidden sensitive configuration
- Improved tech stack description and deployment steps
- Added Chinese/English language switching
- Added detailed OCR service introduction

### 2026-05-31
- Project initialization
- Basic license plate recognition
- Frontend and backend development completed

## License

MIT

## Author

gxt2821

## Repository

https://gitee.com/gxt2821/parking-system
