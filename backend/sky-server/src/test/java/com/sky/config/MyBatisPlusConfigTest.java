package com.sky.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class MyBatisPlusConfigTest {

    @Test
    void mybatisPlusInterceptorShouldRegisterPaginationInnerInterceptor() {
        MybatisPlusInterceptor interceptor = new MyBatisPlusConfig().mybatisPlusInterceptor();

        @SuppressWarnings("unchecked")
        List<InnerInterceptor> innerInterceptors = (List<InnerInterceptor>) ReflectionTestUtils.getField(interceptor, "interceptors");

        assertEquals(1, innerInterceptors.size());
        assertInstanceOf(PaginationInnerInterceptor.class, innerInterceptors.get(0));
    }
}
