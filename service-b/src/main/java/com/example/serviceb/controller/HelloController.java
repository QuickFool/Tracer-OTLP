package com.example.serviceb.controller;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @Autowired
    private Tracer tracer;

    @GetMapping("/hello")
    public String sayHello() {
        Span span = tracer.spanBuilder("service-b.sayHello").startSpan();
        span.setAttribute("destination", "jaeger"); // Только для Jaeger
        try (var scope = span.makeCurrent()) {
            processServiceBStep();
            return "Hello World from Service B";
        } finally {
            span.end();
        }
    }

    private void processServiceBStep() {
        Span span = tracer.spanBuilder("service-b.processServiceBStep").startSpan();
        span.setAttribute("destination", "phoenix"); // Только для Phoenix
        try (var scope = span.makeCurrent()) {
            Thread.sleep(80);
            executeNestedTask();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }

    private void executeNestedTask() {
        Span span = tracer.spanBuilder("service-b.executeNestedTask").startSpan();
        span.setAttribute("destination", "phoenix"); // Только для Phoenix
        try (var scope = span.makeCurrent()) {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            span.recordException(e);
        } finally {
            span.end();
        }
    }
}