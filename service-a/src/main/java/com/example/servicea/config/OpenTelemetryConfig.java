package com.example.servicea.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenTelemetryConfig {

    @Bean
    public OpenTelemetry openTelemetry() {
        // Экспортер для Jaeger (OTLP HTTP)
        OtlpHttpSpanExporter jaegerExporter = OtlpHttpSpanExporter.builder()
                .setEndpoint("http://localhost:4318/v1/traces")
                .build();

        // Экспортер для третьего сервиса (отдельная ручка, которая перешлет в Phoenix)
        OtlpHttpSpanExporter proxyExporter = OtlpHttpSpanExporter.builder()
                .setEndpoint("http://localhost:8083/v1/traces")
                .build();

        // Провайдер трейсов с двумя процессорами
        SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
                .addSpanProcessor(BatchSpanProcessor.builder(jaegerExporter).build())
                .addSpanProcessor(BatchSpanProcessor.builder(proxyExporter).build())
                .build();

        // Создаём OpenTelemetry SDK
        OpenTelemetrySdk openTelemetry = OpenTelemetrySdk.builder()
                .setTracerProvider(tracerProvider)
                .build();

        // Шатдаун для избежания утечек памяти
        Runtime.getRuntime().addShutdownHook(new Thread(tracerProvider::close));

        return openTelemetry;
    }

    @Bean
    public Tracer tracer(OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer("service-a-tracer");
    }
}