package com.example.controller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class OtlpProxyController {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String PHOENIX_ENDPOINT = "http://localhost:4319/v1/traces"; // Порт Phoenix

    @PostMapping(value = "/v1/traces", consumes = {"application/x-protobuf", "application/protobuf", "application/octet-stream"})
    public ResponseEntity<byte[]> receiveAndForwardTraces(@RequestBody byte[] body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/x-protobuf"); // Правильный тип для OTLP protobuf

        HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);

        // Пересылаем в Phoenix
        ResponseEntity<byte[]> phoenixResponse = restTemplate.postForEntity(PHOENIX_ENDPOINT, entity, byte[].class);

        if (!phoenixResponse.getStatusCode().is2xxSuccessful()) {
            // Если ошибка, возвращаем ошибку
            return ResponseEntity.status(phoenixResponse.getStatusCode()).body(phoenixResponse.getBody());
        }

        // Возвращаем пустой успешный ответ (ExportTraceServiceResponse как пустой protobuf)
        byte[] successResponse = new byte[0];
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/x-protobuf")
                .body(successResponse);
    }
}