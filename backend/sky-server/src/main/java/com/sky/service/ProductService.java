package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.ProductDTO;
import com.sky.entity.Product;
import com.sky.result.Result;
import com.sky.vo.ProductListVO;
import com.sky.vo.ProductVO;

import java.util.List;

/**
 * 商品Service
 */
public interface ProductService extends IService<Product> {

    /**
     * 添加商品
     */
    Result<Void> addProduct(ProductDTO productDTO);

    /**
     * 更新商品
     */
    Result<Void> updateProduct(ProductDTO productDTO);

    /**
     * 删除商品
     */
    Result<Void> deleteProduct(Long id);

    /**
     * 根据ID查询商品详情
     */
    Result<ProductVO> getProductById(Long id);

    /**
     * 根据分类ID查询商品列表
     */
    Result<List<ProductListVO>> listByCategoryId(Long categoryId);

    /**
     * 根据商家ID查询商品列表
     */
    Result<List<ProductVO>> listByMerchantId(Long merchantId);

    /**
     * 查询推荐商品
     */
    Result<List<ProductListVO>> listRecommend(Integer limit);

    /**
     * 查询新品
     */
    Result<List<ProductListVO>> listNew(Integer limit);

    /**
     * 查询热销商品
     */
    Result<List<ProductListVO>> listHot(Integer limit);

    /**
     * 上架/下架商品
     */
    Result<Void> updateStatus(Long id, Integer status);

    /**
     * 更新商品推荐状态
     */
    Result<Void> updateRecommend(Long id, Integer isRecommend);

    /**
     * 更新商品新品状态
     */
    Result<Void> updateNew(Long id, Integer isNew);

    /**
     * 更新商品热销状态
     */
    Result<Void> updateHot(Long id, Integer isHot);
}
