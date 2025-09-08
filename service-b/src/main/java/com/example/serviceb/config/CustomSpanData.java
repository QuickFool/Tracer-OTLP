package com.example.serviceb.config;

import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.common.InstrumentationLibraryInfo;
import io.opentelemetry.sdk.common.InstrumentationScopeInfo;
import io.opentelemetry.sdk.internal.InstrumentationScopeUtil;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.data.EventData;
import io.opentelemetry.sdk.trace.data.LinkData;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.data.StatusData;

import java.util.List;

public class CustomSpanData implements SpanData {
    private final SpanContext spanContext;
    private final String parentSpanId;
    private final SpanKind kind;
    private final String name;
    private final long startEpochNanos;
    private final Attributes attributes;
    private final List<EventData> events;
    private final List<LinkData> links;
    private final StatusData status;
    private final long endEpochNanos;
    private final boolean hasEnded;
    private final int totalAttributeCount;
    private final int totalRecordedEvents;
    private final int totalRecordedLinks;
    private final Resource resource;
    private final InstrumentationScopeInfo instrumentationScopeInfo;
    private final InstrumentationLibraryInfo instrumentationLibraryInfo;

    public CustomSpanData(SpanData original, SpanContext newSpanContext, String newParentSpanId) {
        this.spanContext = newSpanContext;
        this.parentSpanId = newParentSpanId;
        this.kind = original.getKind();
        this.name = original.getName();
        this.startEpochNanos = original.getStartEpochNanos();
        this.attributes = original.getAttributes();
        this.events = original.getEvents();
        this.links = original.getLinks();
        this.status = original.getStatus();
        this.endEpochNanos = original.getEndEpochNanos();
        this.hasEnded = original.hasEnded();
        this.totalAttributeCount = original.getTotalAttributeCount();
        this.totalRecordedEvents = original.getTotalRecordedEvents(); // Исправлено
        this.totalRecordedLinks = original.getTotalRecordedLinks(); // Исправлено
        this.resource = original.getResource();
        this.instrumentationScopeInfo = original.getInstrumentationScopeInfo();
        this.instrumentationLibraryInfo = original.getInstrumentationLibraryInfo();
    }

    @Override
    public SpanContext getSpanContext() {
        return spanContext;
    }

    @Override
    public String getParentSpanId() {
        return parentSpanId;
    }

    @Override
    public Resource getResource() {
        return resource;
    }

    @Override
    public InstrumentationScopeInfo getInstrumentationScopeInfo() {
        return instrumentationScopeInfo;
    }

    @Override
    public InstrumentationLibraryInfo getInstrumentationLibraryInfo() {
        return instrumentationLibraryInfo;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SpanKind getKind() {
        return kind;
    }

    @Override
    public long getStartEpochNanos() {
        return startEpochNanos;
    }

    @Override
    public Attributes getAttributes() {
        return attributes;
    }

    @Override
    public List<EventData> getEvents() {
        return events;
    }

    @Override
    public List<LinkData> getLinks() {
        return links;
    }

    @Override
    public StatusData getStatus() {
        return status;
    }

    @Override
    public long getEndEpochNanos() {
        return endEpochNanos;
    }

    @Override
    public boolean hasEnded() {
        return hasEnded;
    }

    @Override
    public int getTotalAttributeCount() {
        return totalAttributeCount;
    }

    @Override
    public int getTotalRecordedEvents() {
        return totalRecordedEvents;
    }

    @Override
    public int getTotalRecordedLinks() {
        return totalRecordedLinks;
    }

    @Override
    public String getTraceId() {
        return spanContext.getTraceId();
    }

    @Override
    public String getSpanId() {
        return spanContext.getSpanId();
    }

    @Override
    public SpanContext getParentSpanContext() {
        return SpanContext.getInvalid(); // Упрощённо, так как parentSpanId задан
    }
}