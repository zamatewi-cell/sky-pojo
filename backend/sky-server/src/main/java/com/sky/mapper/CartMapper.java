package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Cart;
import com.sky.vo.CartVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 购物车Mapper
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    /**
     * 查询用户购物车列表（包含商品信息）
     */
    @Select("SELECT c.*, m.name as merchant_name, p.name as product_name, " +
            "p.image as product_image, p.price as product_price " +
            "FROM cart c " +
            "LEFT JOIN merchant m ON c.merchant_id = m.id " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} " +
            "ORDER BY c.create_time DESC")
    List<CartVO> selectCartVOListByUserId(Long userId);

    /**
     * 根据用户ID和商品ID查询购物车
     */
    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND product_id = #{productId} LIMIT 1")
    Cart selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 更新购物车商品数量
     */
    @Update("UPDATE cart SET quantity = quantity + #{quantity}, update_time = NOW() " +
            "WHERE id = #{cartId}")
    void addQuantity(@Param("cartId") Long cartId, @Param("quantity") Integer quantity);

    /**
     * 更新选中状态
     */
    @Update("UPDATE cart SET selected = #{selected}, update_time = NOW() WHERE id = #{cartId}")
    void updateSelected(@Param("cartId") Long cartId, @Param("selected") Integer selected);

    /**
     * 全选/取消全选
     */
    @Update("UPDATE cart SET selected = #{selected}, update_time = NOW() WHERE user_id = #{userId}")
    void updateAllSelected(@Param("userId") Long userId, @Param("selected") Integer selected);

    /**
     * 清空购物车
     */
    @Update("DELETE FROM cart WHERE user_id = #{userId}")
    void clearByUserId(Long userId);

    /**
     * 查询用户购物车商品总数
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM cart WHERE user_id = #{userId}")
    Integer selectTotalQuantityByUserId(Long userId);

    /**
     * 查询用户选中的购物车商品
     */
    @Select("SELECT c.*, m.name as merchant_name, p.name as product_name, " +
            "p.image as product_image, p.price as product_price, p.stock as product_stock " +
            "FROM cart c " +
            "LEFT JOIN merchant m ON c.merchant_id = m.id " +
            "LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} AND c.selected = 1 " +
            "ORDER BY c.create_time DESC")
    List<CartVO> selectSelectedCartByUserId(Long userId);
}
