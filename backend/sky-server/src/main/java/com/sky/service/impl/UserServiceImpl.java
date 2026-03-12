package com.sky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.PasswordChangeDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserRegisterDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.entity.User;
import com.sky.exception.BaseException;
import com.sky.mapper.UserMapper;
import com.sky.result.Result;
import com.sky.security.AuthFailureTracker;
import com.sky.service.UserService;
import com.sky.utils.JwtUtil;
import com.sky.utils.PasswordUtil;
import com.sky.vo.UserLoginVO;
import com.sky.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private static final int MAX_AVATAR_SIZE = 2 * 1024 * 1024;
    private static final int MAX_BASE64_PAYLOAD_LENGTH = ((MAX_AVATAR_SIZE + 2) / 3) * 4;

    @Autowired
    private UserMapper userMapper;

    @Autowired(required = false)
    private AuthFailureTracker authFailureTracker;

    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.url-prefix}")
    private String uploadUrlPrefix;

    @Override
    public UserLoginVO register(UserRegisterDTO userRegisterDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, userRegisterDTO.getUsername());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BaseException("用户名已存在");
        }

        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, userRegisterDTO.getPhone());
        existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BaseException("手机号已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(userRegisterDTO, user);
        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        user.setLevel(StatusConstant.USER_LEVEL_NORMAL);
        user.setPoints(0);
        user.setStatus(StatusConstant.ENABLE);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        String token = JwtUtil.createToken(user.getId(), user.getUsername(), "user");
        return UserLoginVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .token(token)
                .level(user.getLevel())
                .build();
    }

    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        String password = userLoginDTO.getPassword();
        String authIdentifier = username == null ? "" : username.trim();

        assertAuthNotLocked("user", authIdentifier);

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username)
                .or()
                .eq(User::getPhone, username);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            recordAuthFailure("user", authIdentifier);
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        if (!PasswordUtil.matches(password, user.getPassword())) {
            recordAuthFailure("user", authIdentifier);
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }

        if (user.getStatus().equals(StatusConstant.DISABLE)) {
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }

        recordAuthSuccess("user", authIdentifier);

        LocalDateTime now = LocalDateTime.now();
        user.setLastLoginTime(now);
        if (PasswordUtil.needsUpgrade(user.getPassword())) {
            user.setPassword(PasswordUtil.hashPassword(password));
            user.setUpdateTime(now);
        }
        userMapper.updateById(user);

        String token = JwtUtil.createToken(user.getId(), user.getUsername(), "user");
        return UserLoginVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .token(token)
                .level(user.getLevel())
                .build();
    }

    @Override
    public UserVO getUserInfo() {
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public void updateUserInfo(UserVO userVO) {
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        user.setNickname(userVO.getNickname());
        user.setAvatar(userVO.getAvatar());
        user.setEmail(userVO.getEmail());
        user.setGender(userVO.getGender());
        user.setBirthday(userVO.getBirthday());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public Result<UserVO> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return Result.success(userVO);
    }

    @Override
    public Result<Void> updateUserInfo(Long userId, UserUpdateDTO userUpdateDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (userUpdateDTO.getNickname() != null) {
            user.setNickname(userUpdateDTO.getNickname());
        }
        if (userUpdateDTO.getAvatar() != null) {
            user.setAvatar(userUpdateDTO.getAvatar());
        }
        if (userUpdateDTO.getPhone() != null) {
            user.setPhone(userUpdateDTO.getPhone());
        }
        if (userUpdateDTO.getGender() != null) {
            user.setGender(userUpdateDTO.getGender());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success();
    }

    @Override
    public Result<Void> changePassword(Long userId, PasswordChangeDTO passwordChangeDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordChangeDTO.getNewPassword().equals(passwordChangeDTO.getConfirmPassword())) {
            return Result.error("两次输入的新密码不一致");
        }

        if (!PasswordUtil.matches(passwordChangeDTO.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(PasswordUtil.hashPassword(passwordChangeDTO.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success();
    }

    @Override
    public Result<String> updateAvatar(Long userId, String base64Image) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!StringUtils.hasText(base64Image)) {
            return Result.error("头像数据不能为空");
        }

        try {
            ParsedAvatar parsedAvatar = parseAvatar(base64Image.trim());
            if (parsedAvatar.getContent().length > MAX_AVATAR_SIZE) {
                return Result.error("头像大小不能超过2MB");
            }

            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);

            String filename = "avatar_" + userId + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12)
                    + "." + parsedAvatar.getExtension();
            Path filePath = uploadDir.resolve(filename);
            Files.write(filePath, parsedAvatar.getContent());

            String avatarUrl = buildAvatarUrl(filename);
            user.setAvatar(avatarUrl);
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
            return Result.success(avatarUrl);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (IOException e) {
            log.error("save avatar failed", e);
            return Result.error("头像上传失败");
        }
    }

    private ParsedAvatar parseAvatar(String input) {
        if (!input.startsWith("data:")) {
            throw new IllegalArgumentException("头像图片格式错误，请上传合法的 Data URL");
        }

        int commaIndex = input.indexOf(',');
        if (commaIndex <= 0) {
                throw new IllegalArgumentException("头像数据格式错误");
            }
        String meta = input.substring(5, commaIndex);
        String payload = input.substring(commaIndex + 1).trim();

        if (!meta.contains(";base64")) {
                throw new IllegalArgumentException("头像数据必须为base64格式");
            }
        String extension;
        if (meta.startsWith("image/jpeg") || meta.startsWith("image/jpg")) {
                extension = "jpg";
            } else if (meta.startsWith("image/png")) {
                extension = "png";
            } else if (meta.startsWith("image/webp")) {
                extension = "webp";
            } else if (meta.startsWith("image/gif")) {
                extension = "gif";
            } else {
                throw new IllegalArgumentException("头像格式仅支持jpg/png/webp/gif");
            }

        if (!StringUtils.hasText(payload)) {
            throw new IllegalArgumentException("头像数据不能为空");
        }
        if (payload.length() > MAX_BASE64_PAYLOAD_LENGTH) {
            throw new IllegalArgumentException("头像大小不能超过2MB");
        }

        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(payload);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("头像图片必须是有效的 base64 编码");
        }
        if (decoded.length == 0) {
            throw new IllegalArgumentException("头像数据不能为空");
        }
        if (!matchesImageSignature(decoded, extension)) {
            throw new IllegalArgumentException("头像图片内容与声明格式不匹配");
        }
        return new ParsedAvatar(decoded, extension);
    }

    private boolean matchesImageSignature(byte[] content, String extension) {
        return switch (extension) {
            case "jpg" -> content.length >= 3
                    && (content[0] & 0xFF) == 0xFF
                    && (content[1] & 0xFF) == 0xD8
                    && (content[2] & 0xFF) == 0xFF;
            case "png" -> startsWith(content, new int[]{0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});
            case "gif" -> startsWithAscii(content, "GIF87a") || startsWithAscii(content, "GIF89a");
            case "webp" -> startsWithAscii(content, "RIFF") && containsAsciiAt(content, 8, "WEBP");
            default -> false;
        };
    }

    private boolean startsWith(byte[] content, int[] signature) {
        if (content.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((content[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean startsWithAscii(byte[] content, String signature) {
        return containsAsciiAt(content, 0, signature);
    }

    private boolean containsAsciiAt(byte[] content, int offset, String signature) {
        if (content.length < offset + signature.length()) {
            return false;
        }
        for (int i = 0; i < signature.length(); i++) {
            if ((content[offset + i] & 0xFF) != signature.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private void assertAuthNotLocked(String scope, String identifier) {
        if (authFailureTracker != null) {
            authFailureTracker.assertNotLocked(scope, identifier);
        }
    }

    private void recordAuthFailure(String scope, String identifier) {
        if (authFailureTracker != null) {
            authFailureTracker.recordFailure(scope, identifier);
        }
    }

    private void recordAuthSuccess(String scope, String identifier) {
        if (authFailureTracker != null) {
            authFailureTracker.recordSuccess(scope, identifier);
        }
    }

    private String buildAvatarUrl(String filename) {
        String prefix = StringUtils.hasText(uploadUrlPrefix) ? uploadUrlPrefix.trim() : "/upload/";
        if (!prefix.endsWith("/")) {
            prefix += "/";
        }
        return prefix + filename;
    }

    private static class ParsedAvatar {
        private final byte[] content;
        private final String extension;

        private ParsedAvatar(byte[] content, String extension) {
            this.content = content;
            this.extension = extension;
        }

        private byte[] getContent() {
            return content;
        }

        private String getExtension() {
            return extension;
        }
    }
}
