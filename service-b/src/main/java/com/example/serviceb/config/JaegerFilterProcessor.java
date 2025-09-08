package com.example.serviceb.config;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.context.Context;

public class JaegerFilterProcessor implements SpanProcessor {
    private static final AttributeKey<String> DESTINATION_KEY = AttributeKey.stringKey("destination");

    @Override
    public void onStart(Context parentContext, io.opentelemetry.sdk.trace.ReadWriteSpan span) {
        // Ничего не делаем на старте
    }

    @Override
    public boolean isStartRequired() {
        return false;
    }

    @Override
    public void onEnd(ReadableSpan span) {
        // Фильтрация происходит в process()
    }

    @Override
    public boolean isEndRequired() {
        return false;
    }

    public SpanData process(SpanData spanData) {
        String destination = spanData.getAttributes().get(DESTINATION_KEY);
        if ("jaeger".equals(destination) || "both".equals(destination)) {
            return spanData; // Пропускаем спаны для Jaeger или both
        }
        return null; // Игнорируем остальные (например, phoenix)
    }
}