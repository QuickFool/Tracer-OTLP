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
    private Tracer tracer;

    @GetMapping("/hello")
    public String sayHello() {
        Span span = tracer.spanBuilder("service-a.sayHello").startSpan();
        span.setAttribute("destination", "jaeger"); // Только для Jaeger
        try (var scope = span.makeCurrent()) {
            String intermediateResult = processIntermediateStep();
            String response = restTemplate.getForObject("http://localhost:8082/hello", String.class);
            return "Service A received: " + response;
        } finally {
            span.end();
        }
    }

    private String processIntermediateStep() {
        Span span = tracer.spanBuilder("service-a.processIntermediateStep").startSpan();
        span.setAttribute("destination", "phoenix"); // Только для Phoenix
        try (var scope = span.makeCurrent()) {
            Thread.sleep(100);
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
        Span span = tracer.spanBuilder("service-a.performNestedOperation").startSpan();
        span.setAttribute("destination", "phoenix"); // Только для Phoenix
        try (var scope = span.makeCurrent()) {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }
}