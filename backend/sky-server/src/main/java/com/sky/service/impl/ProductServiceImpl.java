package com.sky.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.RedisConstant;
import com.sky.dto.ProductDTO;
import com.sky.entity.Product;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.utils.RedisUtil;
import com.sky.vo.ProductListVO;
import com.sky.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 商品Service实现
 */
@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional
    public Result<Void> addProduct(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        product.setSales(0);
        product.setStatus(1);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        product.setIsDeleted(0);

        // 设置默认值
        if (product.getIsRecommend() == null) {
            product.setIsRecommend(0);
        }
        if (product.getIsNew() == null) {
            product.setIsNew(0);
        }
        if (product.getIsHot() == null) {
            product.setIsHot(0);
        }

        save(product);
        
        // 清除相关缓存
        clearProductCache(product.getMerchantId(), product.getCategoryId());
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> updateProduct(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        product.setUpdateTime(LocalDateTime.now());

        updateById(product);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.PRODUCT_CACHE_KEY + product.getId());
        clearProductCache(product.getMerchantId(), product.getCategoryId());
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteProduct(Long id) {
        Product product = getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        // 逻辑删除
        product.setIsDeleted(1);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.PRODUCT_CACHE_KEY + id);
        clearProductCache(product.getMerchantId(), product.getCategoryId());
        
        return Result.success();
    }

    @Override
    public Result<ProductVO> getProductById(Long id) {
        // 先从缓存获取
        String cacheKey = RedisConstant.PRODUCT_CACHE_KEY + id;
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            ProductVO productVO = JSON.parseObject(cached.toString(), ProductVO.class);
            return Result.success(productVO);
        }
        
        ProductVO productVO = baseMapper.selectProductVOById(id);
        if (productVO == null) {
            return Result.error("商品不存在");
        }
        
        // 存入缓存
        redisUtil.set(cacheKey, JSON.toJSONString(productVO), RedisConstant.PRODUCT_CACHE_TTL, TimeUnit.MINUTES);
        
        return Result.success(productVO);
    }

    @Override
    public Result<List<ProductListVO>> listByCategoryId(Long categoryId) {
        try {
            // 先从缓存获取
            String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:" + categoryId;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                List<ProductListVO> voList = JSON.parseArray(cached.toString(), ProductListVO.class);
                return Result.success(voList);
            }

            List<Product> list = baseMapper.selectByCategoryId(categoryId);

            List<ProductListVO> voList = (list == null ? Collections.<Product>emptyList() : list).stream().map(product -> {
                ProductListVO vo = new ProductListVO();
                BeanUtils.copyProperties(product, vo);
                return vo;
            }).collect(Collectors.toList());

            // 存入缓存
            redisUtil.set(cacheKey, JSON.toJSONString(voList), RedisConstant.PRODUCT_CACHE_TTL, TimeUnit.MINUTES);
            return Result.success(voList);
        } catch (Exception ex) {
            log.error("查询分类商品失败，categoryId={}", categoryId, ex);
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<List<ProductVO>> listByMerchantId(Long merchantId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getMerchantId, merchantId)
                .eq(Product::getIsDeleted, 0)
                .orderByDesc(Product::getCreateTime);

        List<Product> list = list(wrapper);

        List<ProductVO> voList = list.stream().map(product -> {
            ProductVO vo = new ProductVO();
            BeanUtils.copyProperties(product, vo);
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    @Override
    public Result<List<ProductListVO>> listRecommend(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 6;
        }
        
        try {
            // 先从缓存获取
            String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:" + limit;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                List<ProductListVO> voList = JSON.parseArray(cached.toString(), ProductListVO.class);
                return Result.success(voList);
            }

            List<Product> list;
            try {
                list = baseMapper.selectRecommendList(limit);
            } catch (Exception ex) {
                log.warn("推荐商品查询失败，使用兜底最新商品列表，limit={}", limit, ex);
                list = baseMapper.selectLatestList(limit);
            }

            List<ProductListVO> voList = (list == null ? Collections.<Product>emptyList() : list).stream().map(product -> {
                ProductListVO vo = new ProductListVO();
                BeanUtils.copyProperties(product, vo);
                return vo;
            }).collect(Collectors.toList());

            // 存入缓存
            redisUtil.set(cacheKey, JSON.toJSONString(voList), RedisConstant.PRODUCT_CACHE_TTL, TimeUnit.MINUTES);
            return Result.success(voList);
        } catch (Exception ex) {
            log.error("查询推荐商品失败，limit={}", limit, ex);
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<List<ProductListVO>> listNew(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 6;
        }
        
        try {
            // 先从缓存获取
            String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:" + limit;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                List<ProductListVO> voList = JSON.parseArray(cached.toString(), ProductListVO.class);
                return Result.success(voList);
            }

            List<Product> list;
            try {
                list = baseMapper.selectNewList(limit);
            } catch (Exception ex) {
                log.warn("新品商品查询失败，使用兜底最新商品列表，limit={}", limit, ex);
                list = baseMapper.selectLatestList(limit);
            }

            List<ProductListVO> voList = (list == null ? Collections.<Product>emptyList() : list).stream().map(product -> {
                ProductListVO vo = new ProductListVO();
                BeanUtils.copyProperties(product, vo);
                return vo;
            }).collect(Collectors.toList());

            // 存入缓存
            redisUtil.set(cacheKey, JSON.toJSONString(voList), RedisConstant.PRODUCT_CACHE_TTL, TimeUnit.MINUTES);
            return Result.success(voList);
        } catch (Exception ex) {
            log.error("查询新品商品失败，limit={}", limit, ex);
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<List<ProductListVO>> listHot(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 6;
        }
        
        try {
            // 先从缓存获取
            String cacheKey = RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:" + limit;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                List<ProductListVO> voList = JSON.parseArray(cached.toString(), ProductListVO.class);
                return Result.success(voList);
            }

            List<Product> list;
            try {
                list = baseMapper.selectHotList(limit);
            } catch (Exception ex) {
                log.warn("热销商品查询失败，使用兜底最新商品列表，limit={}", limit, ex);
                list = baseMapper.selectLatestList(limit);
            }

            List<ProductListVO> voList = (list == null ? Collections.<Product>emptyList() : list).stream().map(product -> {
                ProductListVO vo = new ProductListVO();
                BeanUtils.copyProperties(product, vo);
                return vo;
            }).collect(Collectors.toList());

            // 存入缓存
            redisUtil.set(cacheKey, JSON.toJSONString(voList), RedisConstant.PRODUCT_CACHE_TTL, TimeUnit.MINUTES);
            return Result.success(voList);
        } catch (Exception ex) {
            log.error("查询热销商品失败，limit={}", limit, ex);
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());

        updateById(product);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.PRODUCT_CACHE_KEY + id);
        
        return Result.success();
    }

    @Override
    public Result<Void> updateRecommend(Long id, Integer isRecommend) {
        Product product = new Product();
        product.setId(id);
        product.setIsRecommend(isRecommend);
        product.setUpdateTime(LocalDateTime.now());

        updateById(product);
        
        // 清除推荐缓存
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*")
                .forEach(key -> redisUtil.delete(key));
        
        return Result.success();
    }

    @Override
    public Result<Void> updateNew(Long id, Integer isNew) {
        Product product = new Product();
        product.setId(id);
        product.setIsNew(isNew);
        product.setUpdateTime(LocalDateTime.now());

        updateById(product);
        
        // 清除新品缓存
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*")
                .forEach(key -> redisUtil.delete(key));
        
        return Result.success();
    }

    @Override
    public Result<Void> updateHot(Long id, Integer isHot) {
        Product product = new Product();
        product.setId(id);
        product.setIsHot(isHot);
        product.setUpdateTime(LocalDateTime.now());

        updateById(product);
        
        // 清除热销缓存
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*")
                .forEach(key -> redisUtil.delete(key));
        
        return Result.success();
    }
    
    /**
     * 清除商品相关缓存
     */
    private void clearProductCache(Long merchantId, Long categoryId) {
        // 清除分类商品列表缓存
        if (categoryId != null) {
            redisUtil.delete(RedisConstant.PRODUCT_LIST_CACHE_KEY + "category:" + categoryId);
        }
        // 清除推荐、新品、热销缓存
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "recommend:*")
                .forEach(key -> redisUtil.delete(key));
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "new:*")
                .forEach(key -> redisUtil.delete(key));
        redisUtil.keys(RedisConstant.PRODUCT_LIST_CACHE_KEY + "hot:*")
                .forEach(key -> redisUtil.delete(key));
    }
}
