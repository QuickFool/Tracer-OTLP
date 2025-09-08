package com.example.servicea;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class HelloController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private Tracer tracer; // Инжектируем Tracer для создания спанов

    @GetMapping("/hello")
    public String sayHello() {
        // Создаём спан для основного метода
        Span span = tracer.spanBuilder("service-a.sayHello").startSpan();
        try (var scope = span.makeCurrent()) {
            // Вызов вложенного метода
            String intermediateResult = processIntermediateStep();
            String response = restTemplate.getForObject("http://localhost:8082/hello", String.class);
            return "Service A received: " + response;
        } finally {
            span.end();
        }
    }

    private String processIntermediateStep() {
        // Создаём спан для промежуточного метода
        Span span = tracer.spanBuilder("service-a.processIntermediateStep").startSpan();
        try (var scope = span.makeCurrent()) {
            // Искусственная задержка
            Thread.sleep(100);
            // Вызов ещё одного вложенного метода
            performNestedOperation();
            return "Processed intermediate step";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
            return "Interrupted";
        } finally {
            span.end();
        }
    }

    private void performNestedOperation() {
        // Создаём спан для вложенного метода
        Span span = tracer.spanBuilder("service-a.performNestedOperation").startSpan();
        try (var scope = span.makeCurrent()) {
            // Ещё одна задержка для имитации работы
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }
}