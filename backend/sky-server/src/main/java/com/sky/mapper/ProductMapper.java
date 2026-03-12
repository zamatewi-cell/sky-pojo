package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Product;
import com.sky.vo.ProductVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 根据ID查询商品详情（包含分类名称）
     */
    @Select("SELECT p.*, c.name as category_name, m.name as merchant_name FROM product p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "LEFT JOIN merchant m ON p.merchant_id = m.id " +
            "WHERE p.id = #{id} AND p.is_deleted = 0")
    ProductVO selectProductVOById(Long id);

    /**
     * 根据分类ID查询商品列表
     */
    @Select("SELECT * FROM product WHERE category_id = #{categoryId} " +
            "AND status = 1 AND is_deleted = 0 ORDER BY id DESC")
    List<Product> selectByCategoryId(Long categoryId);

    /**
     * 查询推荐商品
     */
    @Select("SELECT * FROM product WHERE is_recommend = 1 " +
            "AND status = 1 AND is_deleted = 0 ORDER BY id DESC LIMIT #{limit}")
    List<Product> selectRecommendList(@Param("limit") Integer limit);

    /**
     * 查询新品
     */
    @Select("SELECT * FROM product WHERE is_new = 1 " +
            "AND status = 1 AND is_deleted = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<Product> selectNewList(@Param("limit") Integer limit);

    /**
     * 查询热销商品
     */
    @Select("SELECT * FROM product WHERE is_hot = 1 " +
            "AND status = 1 AND is_deleted = 0 ORDER BY sales DESC LIMIT #{limit}")
    List<Product> selectHotList(@Param("limit") Integer limit);

    /**
     * 兜底查询最新商品列表（用于兼容旧表结构）
     */
    @Select("SELECT * FROM product WHERE status = 1 AND is_deleted = 0 ORDER BY id DESC LIMIT #{limit}")
    List<Product> selectLatestList(@Param("limit") Integer limit);

    /**
     * 增加销量
     */
    @Update("UPDATE product SET sales = sales + #{quantity} WHERE id = #{productId}")
    void increaseSales(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 扣减库存
     */
    @Update("UPDATE product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 恢复库存（取消订单时使用）
     */
    @Update("UPDATE product SET stock = stock + #{quantity} WHERE id = #{productId}")
    void increaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
