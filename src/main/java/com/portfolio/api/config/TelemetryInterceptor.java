package com.portfolio.api.config;

import com.portfolio.api.services.TelemetryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

@Component
@RequiredArgsConstructor
public class TelemetryInterceptor implements HandlerInterceptor {

    public static final String START_TIME_ATTR = "TELEMETRY_START_TIME";

    private final TelemetryService telemetryService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Object startTimeObj = request.getAttribute(START_TIME_ATTR);
        if (startTimeObj instanceof Long startTime) {
            long duration = System.currentTimeMillis() - startTime;
            String endpoint = resolveEndpoint(request);
            telemetryService.sendHttpRequestTelemetry(endpoint, response.getStatus(), duration);
        }
    }

    private String resolveEndpoint(HttpServletRequest request) {
        Object patternObj = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (patternObj != null) {
            String pattern = patternObj.toString();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && !pattern.startsWith(contextPath)) {
                return contextPath + pattern;
            }
            return pattern;
        }
        String uri = request.getRequestURI();
        return uri != null ? uri : "";
    }
}
