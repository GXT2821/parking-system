from fastapi import FastAPI, File, UploadFile
from fastapi.responses import JSONResponse
from paddleocr import PaddleOCR
import uvicorn
import numpy as np
import cv2
import re

app = FastAPI(title="车牌OCR服务")

ocr = PaddleOCR(
    use_textline_orientation=True,
    lang="ch",
    det_db_thresh=0.3,
    det_db_box_thresh=0.5,
    det_db_unclip_ratio=1.6,
    rec_batch_num=16,
    max_text_length=20,
    use_space=True,
    use_angle_cls=True
)

# 车牌颜色与字体颜色的合法组合
PLATE_COLOR_RULES = {
    'blue': {
        'name': '蓝牌',
        'bg_hsv': {'lower': np.array([90, 30, 30]), 'upper': np.array([140, 255, 255])},
        'font_color': 'white',
        'font_hsv': {'lower': np.array([0, 0, 180]), 'upper': np.array([180, 40, 255])},
        'description': '蓝底白字 - 普通小型车'
    },
    'yellow': {
        'name': '黄牌',
        'bg_hsv': {'lower': np.array([10, 30, 30]), 'upper': np.array([40, 255, 255])},
        'font_color': 'black',
        'font_hsv': {'lower': np.array([0, 0, 0]), 'upper': np.array([180, 255, 60])},
        'description': '黄底黑字 - 大型车、教练车'
    },
    'green': {
        'name': '绿牌',
        'bg_hsv': {'lower': np.array([30, 30, 30]), 'upper': np.array([90, 255, 255])},
        'font_color': 'white',
        'font_hsv': {'lower': np.array([0, 0, 180]), 'upper': np.array([180, 40, 255])},
        'description': '绿底白字 - 新能源车'
    },
    'white': {
        'name': '白牌',
        'bg_hsv': {'lower': np.array([0, 0, 180]), 'upper': np.array([180, 40, 255])},
        'font_color': 'black',
        'font_hsv': {'lower': np.array([0, 0, 0]), 'upper': np.array([180, 255, 60])},
        'description': '白底黑字 - 军牌、警牌'
    },
    'black': {
        'name': '黑牌',
        'bg_hsv': {'lower': np.array([0, 0, 0]), 'upper': np.array([180, 255, 50])},
        'font_color': 'white',
        'font_hsv': {'lower': np.array([0, 0, 180]), 'upper': np.array([180, 40, 255])},
        'description': '黑底白字 - 外资、领事馆'
    }
}


def clean_plate(text: str) -> str:
    """清洗车牌号：去除中间点、空格等OCR常见干扰字符"""
    text = text.replace("·", "").replace("•", "").replace(" ", "")
    text = re.sub(r"[^\u4e00-\u9fa5A-Za-z0-9]", "", text)
    return text


def is_plate_like(text: str) -> bool:
    """
    判断识别结果是否像车牌号
    中国车牌格式：省份简称 + 字母 + 5-6位字母数字
    """
    pattern = r'^[\u4e00-\u9fa5][A-Za-z][A-Za-z0-9]{5,6}$'
    return bool(re.match(pattern, text))


def score_plate(text: str) -> int:
    """给车牌识别结果打分"""
    score = 0
    if is_plate_like(text):
        score += 100
    if 7 <= len(text) <= 8:
        score += 50
    if len(text) >= 2 and text[1].isalpha():
        score += 30
    if len(text) >= 3:
        tail = text[2:]
        if tail.isalnum():
            score += 20
    return score


def detect_plate_color(img):
    """
    检测车牌颜色，返回 (颜色类型, 置信度)
    """
    hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV)
    h, w = img.shape[:2]
    
    best_color = None
    best_ratio = 0
    
    for color_type, rules in PLATE_COLOR_RULES.items():
        mask = cv2.inRange(hsv, rules['bg_hsv']['lower'], rules['bg_hsv']['upper'])
        pixel_count = cv2.countNonZero(mask)
        total_pixels = h * w
        ratio = pixel_count / total_pixels
        
        # 车牌背景通常占图片10%-60%
        if 0.1 < ratio < 0.6 and ratio > best_ratio:
            best_ratio = ratio
            best_color = color_type
    
    return best_color, best_ratio


def verify_font_color(plate_img, expected_font_color):
    """
    验证车牌字体颜色是否符合预期
    """
    hsv = cv2.cvtColor(plate_img, cv2.COLOR_BGR2HSV)
    
    font_rules = {
        'white': {'lower': np.array([0, 0, 180]), 'upper': np.array([180, 40, 255])},
        'black': {'lower': np.array([0, 0, 0]), 'upper': np.array([180, 255, 60])}
    }
    
    if expected_font_color not in font_rules:
        return True  # 未知字体颜色，跳过验证
    
    rule = font_rules[expected_font_color]
    mask = cv2.inRange(hsv, rule['lower'], rule['upper'])
    pixel_count = cv2.countNonZero(mask)
    total_pixels = plate_img.shape[0] * plate_img.shape[1]
    ratio = pixel_count / total_pixels
    
    # 字体通常占车牌区域5%-40%
    return 0.02 < ratio < 0.5


def detect_plate_by_color(img):
    """
    基于颜色检测车牌区域
    同时验证背景色和字体颜色
    """
    hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV)
    h, w = img.shape[:2]
    
    best_region = None
    best_area = 0
    best_color_type = None
    
    for color_type, rules in PLATE_COLOR_RULES.items():
        # 检测背景色
        mask = cv2.inRange(hsv, rules['bg_hsv']['lower'], rules['bg_hsv']['upper'])
        kernel = cv2.getStructuringElement(cv2.MORPH_RECT, (8, 4))
        mask = cv2.morphologyEx(mask, cv2.MORPH_CLOSE, kernel, iterations=2)
        mask = cv2.morphologyEx(mask, cv2.MORPH_OPEN, kernel, iterations=1)
        
        contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
        
        for contour in contours:
            x, y, cw, ch = cv2.boundingRect(contour)
            aspect_ratio = cw / ch if ch > 0 else 0
            
            if 1.5 < aspect_ratio < 6.0:
                area = cw * ch
                min_area = h * w * 0.005
                
                if area > min_area and area > best_area:
                    # 裁剪候选区域
                    expand_x = int(cw * 0.15)
                    expand_y = int(ch * 0.4)
                    x1 = max(0, x - expand_x)
                    y1 = max(0, y - expand_y)
                    x2 = min(w, x + cw + expand_x)
                    y2 = min(h, y + ch + expand_y)
                    
                    candidate = img[y1:y2, x1:x2]
                    
                    # 验证字体颜色
                    if verify_font_color(candidate, rules['font_color']):
                        best_region = (x1, y1, x2, y2)
                        best_area = area
                        best_color_type = color_type
    
    return best_region, best_color_type


def preprocess_image(img):
    """图像预处理"""
    h, w = img.shape[:2]
    min_size = 300
    if h < min_size or w < min_size:
        scale = max(min_size / h, min_size / w)
        new_w = int(w * scale)
        new_h = int(h * scale)
        img = cv2.resize(img, (new_w, new_h), interpolation=cv2.INTER_CUBIC)
    
    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
    denoised = cv2.fastNlMeansDenoising(gray, None, 10, 7, 21)
    blurred = cv2.GaussianBlur(denoised, (3, 3), 0)
    clahe = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8))
    enhanced = clahe.apply(blurred)
    result = cv2.cvtColor(enhanced, cv2.COLOR_GRAY2BGR)
    return result


def recognize_plate(image_bytes: bytes) -> dict:
    """
    识别车牌，返回识别结果和车牌颜色信息
    """
    img_array = np.frombuffer(image_bytes, dtype=np.uint8)
    img = cv2.imdecode(img_array, cv2.IMREAD_COLOR)
    if img is None:
        return {"plate": "", "color": "unknown", "color_name": "未知"}

    # 策略1：颜色定位 + 字体验证
    plate_region, color_type = detect_plate_by_color(img)
    if plate_region is not None:
        x1, y1, x2, y2 = plate_region
        plate_img = img[y1:y2, x1:x2].copy()
        processed_img = preprocess_image(plate_img)
        results = ocr.ocr(processed_img, cls=False)
        if results and results[0]:
            for line in results[0]:
                text = clean_plate(line[1][0])
                conf = line[1][1]
                if conf > 0.4 and is_plate_like(text):
                    return {
                        "plate": text,
                        "color": color_type,
                        "color_name": PLATE_COLOR_RULES[color_type]['name']
                    }

    # 策略2：整图OCR + 颜色检测 + 评分
    plate_color, _ = detect_plate_color(img)
    processed_img = preprocess_image(img)
    results = ocr.ocr(processed_img, cls=False)
    if not results or not results[0]:
        return {"plate": "", "color": "unknown", "color_name": "未知"}

    candidates = []
    for line in results[0]:
        text = clean_plate(line[1][0])
        conf = line[1][1]
        if conf > 0.4 and len(text) >= 2:
            s = score_plate(text)
            candidates.append((text, conf, s))
    
    if not candidates:
        return {"plate": "", "color": plate_color or "unknown", "color_name": PLATE_COLOR_RULES.get(plate_color, {}).get('name', '未知')}
    
    candidates.sort(key=lambda x: (x[2], x[1]), reverse=True)
    
    return {
        "plate": candidates[0][0],
        "color": plate_color or "unknown",
        "color_name": PLATE_COLOR_RULES.get(plate_color, {}).get('name', '未知')
    }


@app.post("/ocr/plate")
async def recognize(file: UploadFile = File(...)):
    content = await file.read()
    result = recognize_plate(content)
    return result


@app.get("/health")
async def health():
    return {"status": "ok"}


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8501)
