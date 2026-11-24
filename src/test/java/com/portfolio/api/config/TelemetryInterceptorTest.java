package com.portfolio.api.config;

import com.portfolio.api.services.TelemetryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.HandlerMapping;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelemetryInterceptorTest {

    @Mock
    private TelemetryService telemetryService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private TelemetryInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new TelemetryInterceptor(telemetryService);
    }

    @Test
    @DisplayName("preHandle should set start time attribute on request and return true")
    void testPreHandle() {
        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
        verify(request).setAttribute(eq(TelemetryInterceptor.START_TIME_ATTR), anyLong());
    }

    @Test
    @DisplayName("afterCompletion should calculate duration and dispatch telemetry with resolved pattern")
    void testAfterCompletionWithPatternAndContextPath() {
        long startTime = System.currentTimeMillis() - 50;
        when(request.getAttribute(TelemetryInterceptor.START_TIME_ATTR)).thenReturn(startTime);
        when(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE)).thenReturn("/messages/{id}");
        when(request.getContextPath()).thenReturn("/api");
        when(response.getStatus()).thenReturn(200);

        interceptor.afterCompletion(request, response, new Object(), null);

        ArgumentCaptor<String> endpointCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> statusCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Long> durationCaptor = ArgumentCaptor.forClass(Long.class);

        verify(telemetryService).sendHttpRequestTelemetry(
                endpointCaptor.capture(),
                statusCaptor.capture(),
                durationCaptor.capture()
        );

        assertEquals("/api/messages/{id}", endpointCaptor.getValue());
        assertEquals(200, statusCaptor.getValue());
        assertTrue(durationCaptor.getValue() >= 50);
    }

    @Test
    @DisplayName("afterCompletion should fallback to URI when pattern attribute is absent")
    void testAfterCompletionFallbackToUri() {
        long startTime = System.currentTimeMillis() - 25;
        when(request.getAttribute(TelemetryInterceptor.START_TIME_ATTR)).thenReturn(startTime);
        when(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE)).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/api/unknown");
        when(response.getStatus()).thenReturn(404);

        interceptor.afterCompletion(request, response, new Object(), null);

        verify(telemetryService).sendHttpRequestTelemetry(eq("/api/unknown"), eq(404), anyLong());
    }

    @Test
    @DisplayName("afterCompletion should do nothing if start time attribute is missing")
    void testAfterCompletionMissingStartTime() {
        when(request.getAttribute(TelemetryInterceptor.START_TIME_ATTR)).thenReturn(null);

        interceptor.afterCompletion(request, response, new Object(), null);

        verify(telemetryService, never()).sendHttpRequestTelemetry(anyString(), anyInt(), anyLong());
    }
}
