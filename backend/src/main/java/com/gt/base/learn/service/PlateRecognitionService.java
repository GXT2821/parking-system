package com.gt.base.learn.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Service
public class PlateRecognitionService {

    @Value("${ocr.service.url}")
    private String ocrServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    public String recognizePlate(MultipartFile file) throws IOException {
        log.info("调用远程OCR服务识别车牌，文件: {}", file.getOriginalFilename());

        ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileResource);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            String url = ocrServiceUrl + "/ocr/plate";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String plate = (String) response.getBody().get("plate");
                log.info("OCR服务返回结果: {}", plate);
                return plate;
            }
        } catch (Exception e) {
            log.error("调用OCR服务失败: {}", e.getMessage());
            throw new RuntimeException("车牌识别服务调用失败: " + e.getMessage());
        }

        return null;
    }
}
