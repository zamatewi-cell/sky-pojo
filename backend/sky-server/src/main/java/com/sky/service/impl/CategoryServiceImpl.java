package com.sky.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.RedisConstant;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.entity.Product;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.utils.RedisUtil;
import com.sky.vo.CategoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 商品分类Service实现
 */
@Service
@Slf4j
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Result<Void> addCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setStatus(1);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setIsDeleted(0);

        save(category);
        
        // 清除缓存
        clearCategoryCache(category.getMerchantId());
        
        return Result.success();
    }

    @Override
    public Result<Void> updateCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setUpdateTime(LocalDateTime.now());

        updateById(category);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.CATEGORY_CACHE_KEY + category.getId());
        clearCategoryCache(category.getMerchantId());
        
        return Result.success();
    }

    @Override
    public Result<Void> deleteCategory(Long id) {
        // 检查分类下是否有商品
        Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getCategoryId, id)
                        .eq(Product::getIsDeleted, 0)
        );

        if (count > 0) {
            return Result.error("该分类下存在商品，无法删除");
        }

        Category category = getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        
        // 逻辑删除
        category.setIsDeleted(1);
        category.setUpdateTime(LocalDateTime.now());
        updateById(category);

        // 清除缓存
        redisUtil.delete(RedisConstant.CATEGORY_CACHE_KEY + id);
        clearCategoryCache(category.getMerchantId());

        return Result.success();
    }

    @Override
    public Result<CategoryVO> getCategoryById(Long id) {
        // 先从缓存获取
        String cacheKey = RedisConstant.CATEGORY_CACHE_KEY + id;
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            CategoryVO categoryVO = JSON.parseObject(cached.toString(), CategoryVO.class);
            return Result.success(categoryVO);
        }
        
        Category category = getById(id);
        if (category == null || category.getIsDeleted() == 1) {
            return Result.error("分类不存在");
        }

        CategoryVO categoryVO = new CategoryVO();
        BeanUtils.copyProperties(category, categoryVO);
        
        // 存入缓存
        redisUtil.set(cacheKey, JSON.toJSONString(categoryVO), RedisConstant.CATEGORY_CACHE_TTL, TimeUnit.MINUTES);
        
        return Result.success(categoryVO);
    }

    @Override
    public Result<List<CategoryVO>> listByMerchantId(Long merchantId) {
        try {
            // 先从缓存获取
            String cacheKey = RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId;
            Object cached = redisUtil.get(cacheKey);
            if (cached != null) {
                List<CategoryVO> voList = JSON.parseArray(cached.toString(), CategoryVO.class);
                return Result.success(voList);
            }

            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getMerchantId, merchantId)
                    .eq(Category::getStatus, 1)
                    .eq(Category::getIsDeleted, 0)
                    .orderByAsc(Category::getSort);

            List<Category> list;
            try {
                list = list(wrapper);
            } catch (Exception ex) {
                log.warn("分类排序字段查询失败，降级按ID排序查询，merchantId={}", merchantId, ex);
                LambdaQueryWrapper<Category> fallbackWrapper = new LambdaQueryWrapper<>();
                fallbackWrapper.eq(Category::getMerchantId, merchantId)
                        .eq(Category::getStatus, 1)
                        .eq(Category::getIsDeleted, 0)
                        .orderByAsc(Category::getId);
                list = list(fallbackWrapper);
            }

            List<CategoryVO> voList = (list != null ? list : Collections.emptyList()).stream().map(category -> {
                CategoryVO vo = new CategoryVO();
                BeanUtils.copyProperties(category, vo);
                return vo;
            }).collect(Collectors.toList());

            // 存入缓存
            redisUtil.set(cacheKey, JSON.toJSONString(voList), RedisConstant.CATEGORY_CACHE_TTL, TimeUnit.MINUTES);
            return Result.success(voList);
        } catch (Exception ex) {
            log.error("查询分类列表失败，merchantId={}", merchantId, ex);
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Category category = getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        
        category.setStatus(status);
        category.setUpdateTime(LocalDateTime.now());

        updateById(category);
        
        // 清除缓存
        redisUtil.delete(RedisConstant.CATEGORY_CACHE_KEY + id);
        clearCategoryCache(category.getMerchantId());
        
        return Result.success();
    }
    
    /**
     * 清除分类缓存
     */
    private void clearCategoryCache(Long merchantId) {
        if (merchantId != null) {
            redisUtil.delete(RedisConstant.CATEGORY_LIST_CACHE_KEY + merchantId);
        }
    }
}
