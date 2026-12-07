package com.project.mingle.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

@Service
public class AiApiService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Flask AI 서버 주소(예: ngrok 공개 주소)는 .env 의 FLASK_API_URL 에서 주입받습니다. ('/analyze' 경로 포함)
    @Value("${flask.api.url}")
    private String flaskApiUrl;

    public Map<String, Object> getAnimalFaceAnalysis(MultipartFile imageFile) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", imageFile.getResource());

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // Flask API에 POST 요청 보내고 응답 받기
        ResponseEntity<Map> response = restTemplate.postForEntity(flaskApiUrl, requestEntity, Map.class);

        return response.getBody();
    }
}
