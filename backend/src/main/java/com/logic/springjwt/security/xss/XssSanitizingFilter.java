package com.logic.springjwt.security.xss;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(100)
public class XssSanitizingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod();
        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
            filterChain.doFilter(new XssSanitizingRequestWrapper(request), response);
        } else {
            filterChain.doFilter(request, response);
        }
    }

    public static class XssSanitizingRequestWrapper extends HttpServletRequestWrapper {
        public XssSanitizingRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return XssSanitizer.sanitize(value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] sanitizedValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                sanitizedValues[i] = XssSanitizer.sanitize(values[i]);
            }
            return sanitizedValues;
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> originalMap = super.getParameterMap();
            if (originalMap == null) {
                return Collections.emptyMap();
            }
            Map<String, String[]> sanitizedMap = new HashMap<>(originalMap.size());
            for (Map.Entry<String, String[]> entry : originalMap.entrySet()) {
                String[] values = entry.getValue();
                if (values != null) {
                    String[] sanitizedValues = new String[values.length];
                    for (int i = 0; i < values.length; i++) {
                        sanitizedValues[i] = XssSanitizer.sanitize(values[i]);
                    }
                    sanitizedMap.put(entry.getKey(), sanitizedValues);
                } else {
                    sanitizedMap.put(entry.getKey(), null);
                }
            }
            return Collections.unmodifiableMap(sanitizedMap);
        }
    }
}
