package com.example.serviceb.controller;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @Autowired
    private Tracer tracer; // Инжектируем Tracer для создания спанов

    @GetMapping("/hello")
    public String sayHello() {
        // Создаём спан для основного метода
        Span span = tracer.spanBuilder("service-b.sayHello").startSpan();
        try (var scope = span.makeCurrent()) {
            // Вызов вложенного метода
            processServiceBStep();
            return "Hello World from Service B";
        } finally {
            span.end();
        }
    }

    private void processServiceBStep() {
        // Создаём спан для промежуточного метода
        Span span = tracer.spanBuilder("service-b.processServiceBStep").startSpan();
        try (var scope = span.makeCurrent()) {
            // Искусственная задержка
            Thread.sleep(80);
            // Вызов ещё одного вложенного метода
            executeNestedTask();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }

    private void executeNestedTask() {
        // Создаём спан для вложенного метода
        Span span = tracer.spanBuilder("service-b.executeNestedTask").startSpan();
        try (var scope = span.makeCurrent()) {
            // Ещё одна задержка
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }
}