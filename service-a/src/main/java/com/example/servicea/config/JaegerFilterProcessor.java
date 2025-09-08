package com.example.servicea.config;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.context.Context;

public class JaegerFilterProcessor implements SpanProcessor {
    private static final AttributeKey<String> DESTINATION_KEY = AttributeKey.stringKey("destination");
    private final SpanProcessor nextProcessor;

    public JaegerFilterProcessor(SpanProcessor nextProcessor) {
        this.nextProcessor = nextProcessor;
    }

    @Override
    public void onStart(Context parentContext, io.opentelemetry.sdk.trace.ReadWriteSpan span) {
        nextProcessor.onStart(parentContext, span);
    }

    @Override
    public boolean isStartRequired() {
        return nextProcessor.isStartRequired();
    }

    @Override
    public void onEnd(ReadableSpan span) {
        String destination = span.getAttribute(DESTINATION_KEY);
        System.out.println("JaegerFilterProcessor: span=" + span.getName() + ", destination=" + destination);
        if ("jaeger".equals(destination) || "both".equals(destination)) {
            nextProcessor.onEnd(span); // Передаём спан в BatchSpanProcessor
        } else {
            System.out.println("JaegerFilterProcessor: skipping span=" + span.getName());
        }
    }

    @Override
    public boolean isEndRequired() {
        return true;
    }

    @Override
    public CompletableResultCode forceFlush() {
        return nextProcessor.forceFlush(); // Исправлено: возвращаем CompletableResultCode
    }

    @Override
    public CompletableResultCode shutdown() {
        return nextProcessor.shutdown(); // Исправлено: метод shutdown тоже возвращает CompletableResultCode
    }
}