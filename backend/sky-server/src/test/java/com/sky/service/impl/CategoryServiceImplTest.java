package com.sky.service.impl;

import com.alibaba.fastjson2.JSON;
import com.sky.constant.RedisConstant;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.entity.Product;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.utils.RedisUtil;
import com.sky.vo.CategoryVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private RedisUtil redisUtil;

    private CategoryServiceImpl categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryServiceImpl();
        ReflectionTestUtils.setField(categoryService, "baseMapper", categoryMapper);
        ReflectionTestUtils.setField(categoryService, "productMapper", productMapper);
        ReflectionTestUtils.setField(categoryService, "redisUtil", redisUtil);
    }

    @Test
    void addCategoryShouldInitializeDefaultsAndClearMerchantCache() {
        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setMerchantId(11L);
        categoryDTO.setName("Hot Drinks");
        categoryDTO.setSort(9);

        when(categoryMapper.insert(any(Category.class))).thenReturn(1);

        Result<Void> result = categoryService.addCategory(categoryDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryMapper).insert(captor.capture());
        Category savedCategory = captor.getValue();
        Assertions.assertEquals(11L, savedCategory.getMerchantId());
        Assertions.assertEquals("Hot Drinks", savedCategory.getName());
        Assertions.assertEquals(9, savedCategory.getSort());
        Assertions.assertEquals(1, savedCategory.getStatus());
        Assertions.assertEquals(0, savedCategory.getIsDeleted());
        Assertions.assertNotNull(savedCategory.getCreateTime());
        Assertions.assertNotNull(savedCategory.getUpdateTime());

        verify(redisUtil).delete(RedisConstant.CATEGORY_LIST_CACHE_KEY + 11L);
    }

    @Test
    void updateCategoryShouldPersistAndInvalidateCaches() {
        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setId(12L);
        categoryDTO.setMerchantId(13L);
        categoryDTO.setName("Cold Drinks");
        categoryDTO.setSort(3);

        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);

        Result<Void> result = categoryService.updateCategory(categoryDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryMapper).updateById(captor.capture());
        Category updatedCategory = captor.getValue();
        Assertions.assertEquals(12L, updatedCategory.getId());
        Assertions.assertEquals(13L, updatedCategory.getMerchantId());
        Assertions.assertEquals("Cold Drinks", updatedCategory.getName());
        Assertions.assertEquals(3, updatedCategory.getSort());
        Assertions.assertNotNull(updatedCategory.getUpdateTime());

        verify(redisUtil).delete(RedisConstant.CATEGORY_CACHE_KEY + 12L);
        verify(redisUtil).delete(RedisConstant.CATEGORY_LIST_CACHE_KEY + 13L);
    }

    @Test
    void updateCategoryShouldSkipMerchantCacheInvalidationWhenMerchantIdMissing() {
        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setId(14L);
        categoryDTO.setName("No Merchant");

        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);

        Result<Void> result = categoryService.updateCategory(categoryDTO);

        Assertions.assertEquals(200, result.getCode());
        verify(redisUtil).delete(RedisConstant.CATEGORY_CACHE_KEY + 14L);
        verify(redisUtil, times(1)).delete(anyString());
    }

    @Test
    void deleteCategoryShouldRejectWhenProductsStillExist() {
        when(productMapper.selectCount(any())).thenReturn(2L);

        Result<Void> result = categoryService.deleteCategory(101L);

        Assertions.assertEquals(500, result.getCode());
        verify(categoryMapper, never()).selectById(anyLong());
        verify(categoryMapper, never()).updateById(any(Category.class));
    }

    @Test
    void deleteCategoryShouldReturnErrorWhenCategoryMissing() {
        when(productMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.selectById(102L)).thenReturn(null);

        Result<Void> result = categoryService.deleteCategory(102L);

        Assertions.assertEquals(500, result.getCode());
        verify(categoryMapper, never()).updateById(any(Category.class));
        verify(redisUtil, never()).delete(anyString());
    }

    @Test
    void deleteCategoryShouldSoftDeleteAndInvalidateCategoryCache() {
        Category category = buildCategory(103L, null, "Soft Delete");
        when(productMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.selectById(103L)).thenReturn(category);
        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);

        Result<Void> result = categoryService.deleteCategory(103L);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryMapper).updateById(captor.capture());
        Category deletedCategory = captor.getValue();
        Assertions.assertEquals(1, deletedCategory.getIsDeleted());
        Assertions.assertNotNull(deletedCategory.getUpdateTime());

        verify(redisUtil).delete(RedisConstant.CATEGORY_CACHE_KEY + 103L);
        verify(redisUtil, times(1)).delete(anyString());
    }

    @Test
    void getCategoryByIdShouldReturnCachedValueWithoutMapperLookup() {
        CategoryVO cachedCategory = buildCategoryVO(201L, 21L, "Cached Category");
        String cacheKey = RedisConstant.CATEGORY_CACHE_KEY + 201L;
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(cachedCategory));

        Result<CategoryVO> result = categoryService.getCategoryById(201L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("Cached Category", result.getData().getName());
        verify(categoryMapper, never()).selectById(anyLong());
    }

    @Test
    void getCategoryByIdShouldLoadFromMapperAndWriteCacheWhenMiss() {
        Category category = buildCategory(202L, 22L, "Fresh Category");
        String cacheKey = RedisConstant.CATEGORY_CACHE_KEY + 202L;

        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(categoryMapper.selectById(202L)).thenReturn(category);

        Result<CategoryVO> result = categoryService.getCategoryById(202L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("Fresh Category", result.getData().getName());
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.CATEGORY_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void getCategoryByIdShouldReturnErrorWhenCategoryMissing() {
        String cacheKey = RedisConstant.CATEGORY_CACHE_KEY + 203L;
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(categoryMapper.selectById(203L)).thenReturn(null);

        Result<CategoryVO> result = categoryService.getCategoryById(203L);

        Assertions.assertEquals(500, result.getCode());
        verify(redisUtil, never()).set(eq(cacheKey), any(), anyLong(), any(TimeUnit.class));
    }

    @Test
    void getCategoryByIdShouldReturnErrorWhenCategoryDeleted() {
        String cacheKey = RedisConstant.CATEGORY_CACHE_KEY + 204L;
        Category category = buildCategory(204L, 24L, "Deleted Category");
        category.setIsDeleted(1);

        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(categoryMapper.selectById(204L)).thenReturn(category);

        Result<CategoryVO> result = categoryService.getCategoryById(204L);

        Assertions.assertEquals(500, result.getCode());
        verify(redisUtil, never()).set(eq(cacheKey), any(), anyLong(), any(TimeUnit.class));
    }

    @Test
    void listByMerchantIdShouldReturnCachedList() {
        Long merchantId = 32L;
        String cacheKey = RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId;
        List<CategoryVO> cachedList = List.of(buildCategoryVO(320L, merchantId, "Cached List"));
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(cachedList));

        Result<List<CategoryVO>> result = categoryService.listByMerchantId(merchantId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Cached List", result.getData().get(0).getName());
        verify(categoryMapper, never()).selectList(any());
    }

    @Test
    void listByMerchantIdShouldFallbackWhenSortQueryFails() {
        Long merchantId = 33L;
        String cacheKey = RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId;
        Category category = buildCategory(301L, merchantId, "Fallback Category");

        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(categoryMapper.selectList(any()))
                .thenThrow(new SilentRuntimeException("sort column missing"))
                .thenReturn(List.of(category));

        Result<List<CategoryVO>> result = categoryService.listByMerchantId(merchantId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Fallback Category", result.getData().get(0).getName());
        verify(categoryMapper, times(2)).selectList(any());
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.CATEGORY_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listByMerchantIdShouldReturnEmptyListWhenMapperReturnsNull() {
        Long merchantId = 34L;
        String cacheKey = RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId;

        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(categoryMapper.selectList(any())).thenReturn(null);

        Result<List<CategoryVO>> result = categoryService.listByMerchantId(merchantId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.CATEGORY_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listByMerchantIdShouldReturnEmptyListWhenUnexpectedExceptionOccurs() {
        Long merchantId = 35L;
        String cacheKey = RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId;

        when(redisUtil.get(cacheKey)).thenThrow(new SilentRuntimeException("redis down"));

        Result<List<CategoryVO>> result = categoryService.listByMerchantId(merchantId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(redisUtil, never()).set(eq(cacheKey), any(), anyLong(), any(TimeUnit.class));
    }

    @Test
    void updateStatusShouldPersistStatusAndInvalidateCaches() {
        Category category = buildCategory(401L, 41L, "Editable Category");
        category.setStatus(1);

        when(categoryMapper.selectById(401L)).thenReturn(category);
        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);

        Result<Void> result = categoryService.updateStatus(401L, 0);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryMapper).updateById(captor.capture());
        Category updatedCategory = captor.getValue();
        Assertions.assertEquals(0, updatedCategory.getStatus());
        Assertions.assertNotNull(updatedCategory.getUpdateTime());

        verify(redisUtil).delete(RedisConstant.CATEGORY_CACHE_KEY + 401L);
        verify(redisUtil).delete(RedisConstant.CATEGORY_LIST_CACHE_KEY + 41L);
    }

    @Test
    void updateStatusShouldReturnErrorWhenCategoryMissing() {
        when(categoryMapper.selectById(402L)).thenReturn(null);

        Result<Void> result = categoryService.updateStatus(402L, 0);

        Assertions.assertEquals(500, result.getCode());
        verify(categoryMapper, never()).updateById(any(Category.class));
        verify(redisUtil, never()).delete(anyString());
    }

    private Category buildCategory(Long id, Long merchantId, String name) {
        Category category = new Category();
        category.setId(id);
        category.setMerchantId(merchantId);
        category.setName(name);
        category.setSort(1);
        category.setStatus(1);
        category.setIsDeleted(0);
        return category;
    }

    private CategoryVO buildCategoryVO(Long id, Long merchantId, String name) {
        CategoryVO categoryVO = new CategoryVO();
        categoryVO.setId(id);
        categoryVO.setMerchantId(merchantId);
        categoryVO.setName(name);
        categoryVO.setSort(2);
        categoryVO.setStatus(1);
        return categoryVO;
    }

    private static class SilentRuntimeException extends RuntimeException {
        private SilentRuntimeException(String message) {
            super(message, null, false, false);
        }
    }
}
