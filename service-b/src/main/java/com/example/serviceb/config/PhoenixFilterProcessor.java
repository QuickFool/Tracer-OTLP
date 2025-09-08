package com.example.serviceb.config;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanId;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.context.Context;
import java.util.UUID;

public class PhoenixFilterProcessor implements SpanProcessor {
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
        if ("phoenix".equals(destination) || "both".equals(destination)) {
            // Создаём новый TraceId для Phoenix, чтобы спаны образовали отдельное дерево
            String newTraceId = UUID.randomUUID().toString().replace("-", "");
            String newParentSpanId = SpanId.getInvalid(); // По умолчанию корневой

            // Если спан имеет parent, задаём фиктивный parent для иерархии
            if (!spanData.getParentSpanId().equals(SpanId.getInvalid())) {
                newParentSpanId = "0000000000000000";
            }

            SpanContext newContext = SpanContext.create(
                    newTraceId,
                    spanData.getSpanId(),
                    TraceFlags.getDefault(),
                    TraceState.getDefault()
            );

            // Возвращаем новый SpanData с изменённым TraceId
            return new CustomSpanData(spanData, newContext, newParentSpanId);
        }
        return null; // Игнорируем остальные
    }
}