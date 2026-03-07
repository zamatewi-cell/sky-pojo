package com.sky.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SecurityHeadersFilterTest {

    @Test
    void doFilterShouldSetStandardHeadersWhenEnabled() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();
        ReflectionTestUtils.setField(filter, "enabled", true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSecure(false);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", response.getHeader("X-Frame-Options"));
        assertEquals("strict-origin-when-cross-origin", response.getHeader("Referrer-Policy"));
        assertEquals("geolocation=(), microphone=(), camera=()", response.getHeader("Permissions-Policy"));
        assertEquals("1; mode=block", response.getHeader("X-XSS-Protection"));
        assertNull(response.getHeader("Strict-Transport-Security"));
    }

    @Test
    void doFilterShouldAddHstsForSecureRequests() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();
        ReflectionTestUtils.setField(filter, "enabled", true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSecure(true);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals("max-age=31536000; includeSubDomains", response.getHeader("Strict-Transport-Security"));
    }

    @Test
    void doFilterShouldSkipHeadersWhenDisabled() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();
        ReflectionTestUtils.setField(filter, "enabled", false);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSecure(true);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertNull(response.getHeader("X-Content-Type-Options"));
        assertNull(response.getHeader("X-Frame-Options"));
        assertNull(response.getHeader("Referrer-Policy"));
        assertNull(response.getHeader("Permissions-Policy"));
        assertNull(response.getHeader("X-XSS-Protection"));
        assertNull(response.getHeader("Strict-Transport-Security"));
    }
}
