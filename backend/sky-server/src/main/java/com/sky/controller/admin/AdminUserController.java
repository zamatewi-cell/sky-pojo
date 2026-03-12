package com.sky.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.MessageConstant;
import com.sky.entity.User;
import com.sky.exception.BaseException;
import com.sky.mapper.UserMapper;
import com.sky.result.Result;
import com.sky.vo.AdminUserVO;
import com.sky.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/user")
@Tag(name = "Admin User API")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    @Operation(summary = "List users")
    public Result<PageResultVO<AdminUserVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .and(query -> query.isNull(User::getIsDeleted).or().eq(User::getIsDeleted, 0))
                .orderByDesc(User::getId);

        if (StringUtils.hasText(keyword)) {
            String normalizedKeyword = keyword.trim();
            wrapper.and(query -> query.like(User::getUsername, normalizedKeyword)
                    .or()
                    .like(User::getPhone, normalizedKeyword)
                    .or()
                    .like(User::getNickname, normalizedKeyword));
        }

        Page<User> userPage = userMapper.selectPage(new Page<>(safePage, safePageSize), wrapper);
        List<AdminUserVO> list = userPage.getRecords().stream()
                .map(this::toAdminUserVO)
                .toList();

        return Result.success(new PageResultVO<>(list, userPage.getTotal(), safePage, safePageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user detail")
    public Result<AdminUserVO> getById(@PathVariable Long id) {
        return Result.success(toAdminUserVO(requireUser(id)));
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "Update user status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = requireUser(id);
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    public Result<Void> delete(@PathVariable Long id) {
        User user = requireUser(id);
        user.setStatus(0);
        user.setIsDeleted(1);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success();
    }

    private User requireUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || Integer.valueOf(1).equals(user.getIsDeleted())) {
            throw new BaseException(MessageConstant.USER_NOT_FOUND);
        }
        return user;
    }

    private AdminUserVO toAdminUserVO(User user) {
        AdminUserVO vo = new AdminUserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
