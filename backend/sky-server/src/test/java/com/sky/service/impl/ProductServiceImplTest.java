package com.sky.service.impl;

import com.alibaba.fastjson2.JSON;
import com.sky.constant.RedisConstant;
import com.sky.dto.ProductDTO;
import com.sky.entity.Product;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.utils.RedisUtil;
import com.sky.vo.ProductListVO;
import com.sky.vo.ProductVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductMapper productMapper;

    @Mock
    private RedisUtil redisUtil;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl();
        ReflectionTestUtils.setField(productService, "baseMapper", productMapper);
        ReflectionTestUtils.setField(productService, "redisUtil", redisUtil);
    }

    @Test
    void addProductShouldApplyDefaultFlagsAndClearRelatedCaches() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setMerchantId(11L);
        productDTO.setCategoryId(21L);
        productDTO.setName("New Product");
        productDTO.setPrice(new BigDecimal("18.80"));
        productDTO.setStock(20);

        when(productMapper.insert(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*"))
                .thenReturn(List.of("sky:product:list:recommend:6"));
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*"))
                .thenReturn(List.of("sky:product:list:new:6"));
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*"))
                .thenReturn(List.of("sky:product:list:hot:6"));

        Result<Void> result = productService.addProduct(productDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).insert(captor.capture());
        Product savedProduct = captor.getValue();
        Assertions.assertEquals(11L, savedProduct.getMerchantId());
        Assertions.assertEquals(21L, savedProduct.getCategoryId());
        Assertions.assertEquals("New Product", savedProduct.getName());
        Assertions.assertEquals(new BigDecimal("18.80"), savedProduct.getPrice());
        Assertions.assertEquals(20, savedProduct.getStock());
        Assertions.assertEquals(0, savedProduct.getSales());
        Assertions.assertEquals(1, savedProduct.getStatus());
        Assertions.assertEquals(0, savedProduct.getIsDeleted());
        Assertions.assertEquals(0, savedProduct.getIsRecommend());
        Assertions.assertEquals(0, savedProduct.getIsNew());
        Assertions.assertEquals(0, savedProduct.getIsHot());

        verify(redisUtil).delete(RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:21");
        verify(redisUtil).delete("sky:product:list:recommend:6");
        verify(redisUtil).delete("sky:product:list:new:6");
        verify(redisUtil).delete("sky:product:list:hot:6");
    }

    @Test
    void addProductShouldPreserveExplicitFlagsWhenProvided() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setMerchantId(12L);
        productDTO.setCategoryId(null);
        productDTO.setName("Preset Flags Product");
        productDTO.setPrice(new BigDecimal("28.80"));
        productDTO.setStock(18);
        productDTO.setIsRecommend(1);
        productDTO.setIsNew(1);
        productDTO.setIsHot(1);

        when(productMapper.insert(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*")).thenReturn(List.of());
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*")).thenReturn(List.of());
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*")).thenReturn(List.of());

        Result<Void> result = productService.addProduct(productDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).insert(captor.capture());
        Product savedProduct = captor.getValue();
        Assertions.assertEquals(1, savedProduct.getIsRecommend());
        Assertions.assertEquals(1, savedProduct.getIsNew());
        Assertions.assertEquals(1, savedProduct.getIsHot());
        verify(redisUtil, never()).delete(RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:null");
    }

    @Test
    void getProductByIdShouldReturnCachedValueWithoutMapperLookup() {
        ProductVO cachedProduct = buildProductVO(101L, "Cached Product");
        String cacheKey = RedisConstant.PRODUCT_CACHE_KEY + 101L;
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(cachedProduct));

        Result<ProductVO> result = productService.getProductById(101L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(101L, result.getData().getId());
        Assertions.assertEquals("Cached Product", result.getData().getName());
        verify(productMapper, never()).selectProductVOById(anyLong());
        verify(redisUtil, never()).set(eq(cacheKey), any(), anyLong(), eq(TimeUnit.MINUTES));
    }

    @Test
    void getProductByIdShouldLoadFromMapperAndWriteCacheWhenMiss() {
        ProductVO dbProduct = buildProductVO(102L, "DB Product");
        String cacheKey = RedisConstant.PRODUCT_CACHE_KEY + 102L;
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectProductVOById(102L)).thenReturn(dbProduct);

        Result<ProductVO> result = productService.getProductById(102L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("DB Product", result.getData().getName());
        verify(productMapper).selectProductVOById(102L);
        verify(redisUtil).set(eq(cacheKey), eq(JSON.toJSONString(dbProduct)),
                eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void getProductByIdShouldReturnErrorWhenMapperReturnsNull() {
        String cacheKey = RedisConstant.PRODUCT_CACHE_KEY + 103L;
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectProductVOById(103L)).thenReturn(null);

        Result<ProductVO> result = productService.getProductById(103L);

        Assertions.assertEquals(500, result.getCode());
        Assertions.assertNull(result.getData());
        verify(productMapper).selectProductVOById(103L);
    }

    @Test
    void listByCategoryIdShouldReturnCachedValueWithoutMapperLookup() {
        ProductListVO cached = new ProductListVO();
        cached.setId(111L);
        cached.setName("Cached Category Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:8";
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(List.of(cached)));

        Result<List<ProductListVO>> result = productService.listByCategoryId(8L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Cached Category Product", result.getData().get(0).getName());
        verify(productMapper, never()).selectByCategoryId(8L);
    }

    @Test
    void listByCategoryIdShouldCacheEmptyListWhenMapperReturnsNull() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:9";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectByCategoryId(9L)).thenReturn(null);

        Result<List<ProductListVO>> result = productService.listByCategoryId(9L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(redisUtil).set(eq(cacheKey), eq("[]"), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listByCategoryIdShouldMapProductsWhenMapperReturnsRows() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:7";
        Product mappedProduct = buildProduct(107L, "Mapped Category Product");
        mappedProduct.setCategoryId(7L);
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectByCategoryId(7L)).thenReturn(List.of(mappedProduct));

        Result<List<ProductListVO>> result = productService.listByCategoryId(7L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(107L, result.getData().get(0).getId());
        Assertions.assertEquals("Mapped Category Product", result.getData().get(0).getName());
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listByCategoryIdShouldReturnEmptyListWhenQueryThrows() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:10";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectByCategoryId(10L)).thenThrow(new SilentRuntimeException("category query failed"));

        Result<List<ProductListVO>> result = productService.listByCategoryId(10L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(redisUtil, never()).set(eq(cacheKey), any(), anyLong(), eq(TimeUnit.MINUTES));
    }

    @Test
    void listByMerchantIdShouldMapProductsToVoList() {
        Product product = buildProduct(120L, "Merchant Product");
        product.setMerchantId(77L);
        when(productMapper.selectList(any())).thenReturn(List.of(product));

        Result<List<ProductVO>> result = productService.listByMerchantId(77L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(120L, result.getData().get(0).getId());
        Assertions.assertEquals("Merchant Product", result.getData().get(0).getName());
    }

    @Test
    void listRecommendShouldFallbackToLatestListWhenPrimaryQueryFails() {
        Product latestProduct = buildProduct(201L, "Fallback Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:4";

        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectRecommendList(4)).thenThrow(new SilentRuntimeException("legacy schema mismatch"));
        when(productMapper.selectLatestList(4)).thenReturn(List.of(latestProduct));

        Result<List<ProductListVO>> result = productService.listRecommend(4);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Fallback Product", result.getData().get(0).getName());
        verify(productMapper).selectRecommendList(4);
        verify(productMapper).selectLatestList(4);
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listRecommendShouldReturnCachedValueAndUseDefaultLimitWhenLimitIsNull() {
        ProductListVO cached = new ProductListVO();
        cached.setId(204L);
        cached.setName("Cached Recommend Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:6";
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(List.of(cached)));

        Result<List<ProductListVO>> result = productService.listRecommend(null);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Cached Recommend Product", result.getData().get(0).getName());
        verify(productMapper, never()).selectRecommendList(6);
        verify(productMapper, never()).selectLatestList(6);
    }

    @Test
    void listRecommendShouldCacheEmptyListWhenLimitIsNonPositiveAndQueryReturnsNull() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:6";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectRecommendList(6)).thenReturn(null);

        Result<List<ProductListVO>> result = productService.listRecommend(0);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper).selectRecommendList(6);
        verify(productMapper, never()).selectLatestList(6);
        verify(redisUtil).set(eq(cacheKey), eq("[]"), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listRecommendShouldReturnEmptyListWhenUnexpectedExceptionOccurs() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:5";
        when(redisUtil.get(cacheKey)).thenThrow(new SilentRuntimeException("redis recommend failed"));

        Result<List<ProductListVO>> result = productService.listRecommend(5);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper, never()).selectRecommendList(5);
        verify(productMapper, never()).selectLatestList(5);
    }

    @Test
    void listNewShouldUseDefaultLimitAndFallbackToLatestList() {
        Product latestProduct = buildProduct(202L, "New Fallback Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:6";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectNewList(6)).thenThrow(new SilentRuntimeException("new list failed"));
        when(productMapper.selectLatestList(6)).thenReturn(List.of(latestProduct));

        Result<List<ProductListVO>> result = productService.listNew(null);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("New Fallback Product", result.getData().get(0).getName());
        verify(productMapper).selectNewList(6);
        verify(productMapper).selectLatestList(6);
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listNewShouldReturnCachedValueForPositiveLimit() {
        ProductListVO cached = new ProductListVO();
        cached.setId(205L);
        cached.setName("Cached New Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:5";
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(List.of(cached)));

        Result<List<ProductListVO>> result = productService.listNew(5);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Cached New Product", result.getData().get(0).getName());
        verify(productMapper, never()).selectNewList(5);
        verify(productMapper, never()).selectLatestList(5);
    }

    @Test
    void listNewShouldCacheEmptyListWhenLimitIsNonPositiveAndMapperReturnsNull() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:6";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectNewList(6)).thenReturn(null);

        Result<List<ProductListVO>> result = productService.listNew(0);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper).selectNewList(6);
        verify(productMapper, never()).selectLatestList(6);
        verify(redisUtil).set(eq(cacheKey), eq("[]"), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listNewShouldReturnEmptyListWhenUnexpectedExceptionOccurs() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:5";
        when(redisUtil.get(cacheKey)).thenThrow(new SilentRuntimeException("redis new failed"));

        Result<List<ProductListVO>> result = productService.listNew(5);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper, never()).selectNewList(5);
        verify(productMapper, never()).selectLatestList(5);
    }

    @Test
    void listHotShouldReturnCachedValueWithoutMapperLookup() {
        ProductListVO cached = new ProductListVO();
        cached.setId(203L);
        cached.setName("Cached Hot Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:5";
        when(redisUtil.get(cacheKey)).thenReturn(JSON.toJSONString(List.of(cached)));

        Result<List<ProductListVO>> result = productService.listHot(5);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Cached Hot Product", result.getData().get(0).getName());
        verify(productMapper, never()).selectHotList(5);
        verify(productMapper, never()).selectLatestList(5);
    }

    @Test
    void listHotShouldFallbackToLatestListWhenPrimaryQueryFails() {
        Product latestProduct = buildProduct(2061L, "Hot Fallback Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:4";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectHotList(4)).thenThrow(new SilentRuntimeException("hot list failed"));
        when(productMapper.selectLatestList(4)).thenReturn(List.of(latestProduct));

        Result<List<ProductListVO>> result = productService.listHot(4);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Hot Fallback Product", result.getData().get(0).getName());
        verify(productMapper).selectHotList(4);
        verify(productMapper).selectLatestList(4);
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listHotShouldQueryMapperWhenLimitIsNonPositiveAndCacheMisses() {
        Product hotProduct = buildProduct(206L, "Fresh Hot Product");
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:6";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectHotList(6)).thenReturn(List.of(hotProduct));

        Result<List<ProductListVO>> result = productService.listHot(0);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals("Fresh Hot Product", result.getData().get(0).getName());
        verify(productMapper).selectHotList(6);
        verify(redisUtil).set(eq(cacheKey), any(), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listHotShouldCacheEmptyListWhenLimitIsNullAndMapperReturnsNull() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:6";
        when(redisUtil.get(cacheKey)).thenReturn(null);
        when(productMapper.selectHotList(6)).thenReturn(null);

        Result<List<ProductListVO>> result = productService.listHot(null);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper).selectHotList(6);
        verify(productMapper, never()).selectLatestList(6);
        verify(redisUtil).set(eq(cacheKey), eq("[]"), eq(RedisConstant.PRODUCT_CACHE_TTL), eq(TimeUnit.MINUTES));
    }

    @Test
    void listHotShouldReturnEmptyListWhenUnexpectedExceptionOccurs() {
        String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:5";
        when(redisUtil.get(cacheKey)).thenThrow(new SilentRuntimeException("redis hot failed"));

        Result<List<ProductListVO>> result = productService.listHot(5);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().isEmpty());
        verify(productMapper, never()).selectHotList(5);
        verify(productMapper, never()).selectLatestList(5);
    }

    @Test
    void updateProductShouldDeleteDetailAndListCaches() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(301L);
        productDTO.setMerchantId(31L);
        productDTO.setCategoryId(41L);
        productDTO.setName("Updated Product");
        productDTO.setPrice(new BigDecimal("29.90"));
        productDTO.setStock(12);

        when(productMapper.updateById(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*"))
                .thenReturn(List.of("sky:product:list:recommend:6", "sky:product:list:recommend:10"));
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*"))
                .thenReturn(List.of("sky:product:list:new:6"));
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*"))
                .thenReturn(List.of("sky:product:list:hot:6"));

        Result<Void> result = productService.updateProduct(productDTO);

        Assertions.assertEquals(200, result.getCode());
        verify(redisUtil).delete(RedisConstant.PRODUCT_CACHE_KEY + 301L);
        verify(redisUtil).delete(RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:41");
        verify(redisUtil).delete("sky:product:list:recommend:6");
        verify(redisUtil).delete("sky:product:list:recommend:10");
        verify(redisUtil).delete("sky:product:list:new:6");
        verify(redisUtil).delete("sky:product:list:hot:6");
    }

    @Test
    void updateStatusShouldPersistStatusAndDeleteDetailCache() {
        when(productMapper.updateById(any(Product.class))).thenReturn(1);

        Result<Void> result = productService.updateStatus(350L, 0);

        Assertions.assertEquals(200, result.getCode());
        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).updateById(captor.capture());
        Assertions.assertEquals(350L, captor.getValue().getId());
        Assertions.assertEquals(0, captor.getValue().getStatus());
        verify(redisUtil).delete(RedisConstant.PRODUCT_CACHE_KEY + 350L);
    }

    @Test
    void updateRecommendShouldDeleteRecommendCaches() {
        when(productMapper.updateById(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*"))
                .thenReturn(List.of("sky:product:list:recommend:6", "sky:product:list:recommend:10"));

        Result<Void> result = productService.updateRecommend(360L, 1);

        Assertions.assertEquals(200, result.getCode());
        verify(redisUtil).delete("sky:product:list:recommend:6");
        verify(redisUtil).delete("sky:product:list:recommend:10");
    }

    @Test
    void updateNewShouldDeleteNewCaches() {
        when(productMapper.updateById(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*"))
                .thenReturn(List.of("sky:product:list:new:6"));

        Result<Void> result = productService.updateNew(370L, 1);

        Assertions.assertEquals(200, result.getCode());
        verify(redisUtil).delete("sky:product:list:new:6");
    }

    @Test
    void updateHotShouldDeleteHotCaches() {
        when(productMapper.updateById(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*"))
                .thenReturn(List.of("sky:product:list:hot:6"));

        Result<Void> result = productService.updateHot(380L, 1);

        Assertions.assertEquals(200, result.getCode());
        verify(redisUtil).delete("sky:product:list:hot:6");
    }

    @Test
    void deleteProductShouldMarkDeletedAndClearCaches() {
        Product product = buildProduct(401L, "Delete Me");
        product.setCategoryId(51L);
        product.setMerchantId(61L);

        when(productMapper.selectById(401L)).thenReturn(product);
        when(productMapper.updateById(any(Product.class))).thenReturn(1);
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*"))
                .thenReturn(List.of("sky:product:list:recommend:6"));
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*"))
                .thenReturn(List.of());
        when(redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*"))
                .thenReturn(List.of("sky:product:list:hot:6"));

        Result<Void> result = productService.deleteProduct(401L);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).updateById(captor.capture());
        Product updatedProduct = captor.getValue();
        Assertions.assertEquals(1, updatedProduct.getIsDeleted());
        Assertions.assertNotNull(updatedProduct.getUpdateTime());

        verify(redisUtil).delete(RedisConstant.PRODUCT_CACHE_KEY + 401L);
        verify(redisUtil).delete(RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:51");
        verify(redisUtil).delete("sky:product:list:recommend:6");
        verify(redisUtil).delete("sky:product:list:hot:6");
    }

    @Test
    void deleteProductShouldReturnErrorWhenProductDoesNotExist() {
        when(productMapper.selectById(499L)).thenReturn(null);

        Result<Void> result = productService.deleteProduct(499L);

        Assertions.assertEquals(500, result.getCode());
        verifyNoInteractions(redisUtil);
    }

    private Product buildProduct(Long id, String name) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(new BigDecimal("19.90"));
        product.setOriginalPrice(new BigDecimal("22.90"));
        product.setSales(8);
        product.setIsRecommend(1);
        product.setIsNew(0);
        product.setIsHot(1);
        product.setStatus(1);
        product.setStock(30);
        product.setIsDeleted(0);
        return product;
    }

    private ProductVO buildProductVO(Long id, String name) {
        ProductVO productVO = new ProductVO();
        productVO.setId(id);
        productVO.setName(name);
        productVO.setPrice(new BigDecimal("15.80"));
        productVO.setStock(16);
        productVO.setStatus(1);
        return productVO;
    }

    private static class SilentRuntimeException extends RuntimeException {
        private SilentRuntimeException(String message) {
            super(message, null, false, false);
        }
    }
}
