package com.sky.config;

import com.sky.interceptor.AuthRateLimitInterceptor;
import com.sky.interceptor.JwtTokenInterceptor;
import com.sky.json.JacksonObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.handler.MappedInterceptor;
import org.springframework.web.context.support.StaticWebApplicationContext;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class WebMvcConfigurationTest {

    @Test
    void extendMessageConvertersShouldPrependJacksonObjectMapper() {
        WebMvcConfiguration configuration = newConfiguration("*");
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new StringHttpMessageConverter());

        configuration.extendMessageConverters(converters);

        assertInstanceOf(MappingJackson2HttpMessageConverter.class, converters.get(0));
        MappingJackson2HttpMessageConverter converter = (MappingJackson2HttpMessageConverter) converters.get(0);
        assertInstanceOf(JacksonObjectMapper.class, converter.getObjectMapper());
        assertInstanceOf(StringHttpMessageConverter.class, converters.get(1));
    }

    @Test
    void addResourceHandlersShouldRegisterUploadMapping() {
        WebMvcConfiguration configuration = newConfiguration("*");
        ResourceHandlerRegistry registry = new ResourceHandlerRegistry(new StaticWebApplicationContext(), new MockServletContext());

        configuration.addResourceHandlers(registry);

        assertTrue(registry.hasMappingForPattern("/upload/**"));
        @SuppressWarnings("unchecked")
        List<Object> registrations = (List<Object>) ReflectionTestUtils.getField(registry, "registrations");
        Object registration = registrations.get(0);
        @SuppressWarnings("unchecked")
        List<String> resourceLocations = (List<String>) ReflectionTestUtils.getField(registration, "locationValues");
        assertIterableEquals(List.of("file:E:/uploads/"), resourceLocations);
    }

    @Test
    void addInterceptorsShouldRegisterJwtInterceptorWithExpectedPaths() {
        AuthRateLimitInterceptor authRateLimitInterceptor = mock(AuthRateLimitInterceptor.class);
        JwtTokenInterceptor interceptor = mock(JwtTokenInterceptor.class);
        WebMvcConfiguration configuration = newConfiguration("*");
        ReflectionTestUtils.setField(configuration, "authRateLimitInterceptor", authRateLimitInterceptor);
        ReflectionTestUtils.setField(configuration, "jwtTokenInterceptor", interceptor);
        InterceptorRegistry registry = new InterceptorRegistry();

        configuration.addInterceptors(registry);

        @SuppressWarnings("unchecked")
        List<Object> registrations = (List<Object>) ReflectionTestUtils.getField(registry, "registrations");
        Object authRegistration = registrations.get(0);
        Object authRegisteredInterceptor = ReflectionTestUtils.getField(authRegistration, "interceptor");
        @SuppressWarnings("unchecked")
        List<String> authIncludePatterns = (List<String>) ReflectionTestUtils.getField(authRegistration, "includePatterns");

        Object registration = registrations.get(1);
        Object registeredInterceptor = ReflectionTestUtils.getField(registration, "interceptor");
        @SuppressWarnings("unchecked")
        List<String> includePatterns = (List<String>) ReflectionTestUtils.getField(registration, "includePatterns");
        @SuppressWarnings("unchecked")
        List<String> excludePatterns = (List<String>) ReflectionTestUtils.getField(registration, "excludePatterns");

        assertSameInterceptor(authRateLimitInterceptor, authRegisteredInterceptor);
        assertIterableEquals(List.of("/user/login", "/user/register", "/admin/login", "/merchant/login"), authIncludePatterns);
        assertSameInterceptor(interceptor, registeredInterceptor);
        assertIterableEquals(List.of("/**"), includePatterns);
        assertTrue(excludePatterns.contains("/user/login"));
        assertTrue(excludePatterns.contains("/admin/login"));
        assertTrue(excludePatterns.contains("/merchant/login"));
        assertTrue(excludePatterns.contains("/user/category/**"));
        assertTrue(excludePatterns.contains("/user/product/**"));
        assertTrue(excludePatterns.contains("/upload/**"));
    }

    @Test
    void addCorsMappingsShouldUseWildcardOriginPatternsWhenConfiguredAsWildcard() {
        WebMvcConfiguration configuration = newConfiguration("*");
        CorsRegistry registry = new CorsRegistry();

        configuration.addCorsMappings(registry);

        CorsConfiguration corsConfiguration = firstCorsConfiguration(registry);
        assertIterableEquals(List.of("*"), corsConfiguration.getAllowedOriginPatterns());
        assertIterableEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"), corsConfiguration.getAllowedMethods());
        assertIterableEquals(List.of("*"), corsConfiguration.getAllowedHeaders());
        assertEquals(3600L, corsConfiguration.getMaxAge());
    }

    @Test
    void addCorsMappingsShouldUseExplicitOriginsAndAllowCredentials() {
        WebMvcConfiguration configuration = newConfiguration("https://a.example, https://b.example");
        CorsRegistry registry = new CorsRegistry();

        configuration.addCorsMappings(registry);

        CorsConfiguration corsConfiguration = firstCorsConfiguration(registry);
        assertIterableEquals(List.of("https://a.example", "https://b.example"), corsConfiguration.getAllowedOrigins());
        assertIterableEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"), corsConfiguration.getAllowedMethods());
        assertIterableEquals(List.of("*"), corsConfiguration.getAllowedHeaders());
        assertEquals(Boolean.TRUE, corsConfiguration.getAllowCredentials());
        assertEquals(3600L, corsConfiguration.getMaxAge());
    }

    @Test
    void addCorsMappingsShouldTreatBlankOriginsAsWildcard() {
        WebMvcConfiguration configuration = newConfiguration(" , ");
        CorsRegistry registry = new CorsRegistry();

        configuration.addCorsMappings(registry);

        CorsConfiguration corsConfiguration = firstCorsConfiguration(registry);
        assertIterableEquals(List.of("*"), corsConfiguration.getAllowedOriginPatterns());
        assertIterableEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"), corsConfiguration.getAllowedMethods());
    }

    @Test
    void addCorsMappingsShouldSupportSingleExplicitOrigin() {
        WebMvcConfiguration configuration = newConfiguration("https://single.example");
        CorsRegistry registry = new CorsRegistry();

        configuration.addCorsMappings(registry);

        CorsConfiguration corsConfiguration = firstCorsConfiguration(registry);
        assertIterableEquals(List.of("https://single.example"), corsConfiguration.getAllowedOrigins());
        assertEquals(Boolean.TRUE, corsConfiguration.getAllowCredentials());
    }

    private WebMvcConfiguration newConfiguration(String allowedOrigins) {
        WebMvcConfiguration configuration = new WebMvcConfiguration();
        ReflectionTestUtils.setField(configuration, "authRateLimitInterceptor", mock(AuthRateLimitInterceptor.class));
        ReflectionTestUtils.setField(configuration, "jwtTokenInterceptor", mock(JwtTokenInterceptor.class));
        ReflectionTestUtils.setField(configuration, "uploadPath", "E:/uploads/");
        ReflectionTestUtils.setField(configuration, "allowedOrigins", allowedOrigins);
        return configuration;
    }

    private CorsConfiguration firstCorsConfiguration(CorsRegistry registry) {
        @SuppressWarnings("unchecked")
        List<Object> registrations = (List<Object>) ReflectionTestUtils.getField(registry, "registrations");
        Object registration = registrations.get(0);
        CorsConfiguration config = (CorsConfiguration) ReflectionTestUtils.getField(registration, "config");
        assertNotNull(config);
        return config;
    }

    private void assertSameInterceptor(Object expected, Object registeredInterceptor) {
        if (registeredInterceptor instanceof MappedInterceptor mappedInterceptor) {
            assertEquals(expected, mappedInterceptor.getInterceptor());
            return;
        }
        assertEquals(expected, registeredInterceptor);
    }
}
