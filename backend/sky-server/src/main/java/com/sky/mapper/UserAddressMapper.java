package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户地址Mapper
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {

    /**
     * 查询用户地址列表
     */
    @Select("SELECT * FROM user_address WHERE user_id = #{userId} AND is_deleted = 0 ORDER BY is_default DESC, create_time DESC")
    List<UserAddress> selectByUserId(Long userId);

    /**
     * 查询用户默认地址
     */
    @Select("SELECT * FROM user_address WHERE user_id = #{userId} AND is_default = 1 AND is_deleted = 0 LIMIT 1")
    UserAddress selectDefaultByUserId(Long userId);

    /**
     * 取消用户所有默认地址
     */
    @Update("UPDATE user_address SET is_default = 0 WHERE user_id = #{userId} AND is_deleted = 0")
    void clearDefaultByUserId(Long userId);

    /**
     * 查询用户可用地址中的第一条（用于补默认地址）
     */
    @Select("SELECT * FROM user_address WHERE user_id = #{userId} AND is_deleted = 0 ORDER BY create_time DESC, id DESC LIMIT 1")
    UserAddress selectFirstByUserId(Long userId);

    /**
     * 按用户和地址ID查询地址
     */
    @Select("SELECT * FROM user_address WHERE id = #{addressId} AND user_id = #{userId} AND is_deleted = 0 LIMIT 1")
    UserAddress selectByIdAndUserId(Long addressId, Long userId);
}
