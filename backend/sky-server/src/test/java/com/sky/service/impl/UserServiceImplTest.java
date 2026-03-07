package com.sky.service.impl;

import com.sky.dto.PasswordChangeDTO;
import com.sky.dto.UserRegisterDTO;
import com.sky.entity.User;
import com.sky.exception.BaseException;
import com.sky.mapper.UserMapper;
import com.sky.result.Result;
import com.sky.vo.UserLoginVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @TempDir
    Path tempDir;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        ReflectionTestUtils.setField(userService, "userMapper", userMapper);
        ReflectionTestUtils.setField(userService, "uploadPath", tempDir.toString());
        ReflectionTestUtils.setField(userService, "uploadUrlPrefix", "/upload/avatar");
    }

    @Test
    void registerShouldHashPasswordAndReturnToken() {
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("new-user");
        registerDTO.setPassword("plain-pass");
        registerDTO.setPhone("13800000000");
        registerDTO.setNickname("New User");

        when(userMapper.selectOne(any())).thenReturn(null).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(501L);
            return 1;
        });

        UserLoginVO result = userService.register(registerDTO);

        Assertions.assertEquals(501L, result.getId());
        Assertions.assertEquals("new-user", result.getUsername());
        Assertions.assertEquals("New User", result.getNickname());
        Assertions.assertNotNull(result.getToken());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        Assertions.assertEquals("new-user", savedUser.getUsername());
        Assertions.assertEquals("13800000000", savedUser.getPhone());
        Assertions.assertEquals(
                DigestUtils.md5DigestAsHex("plain-pass".getBytes(StandardCharsets.UTF_8)),
                savedUser.getPassword()
        );
        Assertions.assertEquals(1, savedUser.getLevel());
        Assertions.assertEquals(0, savedUser.getPoints());
        Assertions.assertEquals(1, savedUser.getStatus());
        Assertions.assertNotNull(savedUser.getCreateTime());
        Assertions.assertNotNull(savedUser.getUpdateTime());
    }

    @Test
    void registerShouldThrowWhenUsernameAlreadyExists() {
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("existing-user");
        registerDTO.setPassword("plain-pass");
        registerDTO.setPhone("13800000001");

        User existingUser = new User();
        existingUser.setId(601L);
        existingUser.setUsername("existing-user");
        when(userMapper.selectOne(any())).thenReturn(existingUser);

        Assertions.assertThrows(BaseException.class, () -> userService.register(registerDTO));
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void changePasswordShouldUpdateStoredHashWhenOldPasswordMatches() {
        Long userId = 701L;
        User user = new User();
        user.setId(userId);
        user.setPassword(DigestUtils.md5DigestAsHex("old-pass".getBytes(StandardCharsets.UTF_8)));

        PasswordChangeDTO passwordChangeDTO = new PasswordChangeDTO();
        passwordChangeDTO.setOldPassword("old-pass");
        passwordChangeDTO.setNewPassword("new-pass");
        passwordChangeDTO.setConfirmPassword("new-pass");

        when(userMapper.selectById(userId)).thenReturn(user);

        Result<Void> result = userService.changePassword(userId, passwordChangeDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        Assertions.assertEquals(
                DigestUtils.md5DigestAsHex("new-pass".getBytes(StandardCharsets.UTF_8)),
                updatedUser.getPassword()
        );
        Assertions.assertNotNull(updatedUser.getUpdateTime());
    }

    @Test
    void changePasswordShouldReturnErrorWhenConfirmationDoesNotMatch() {
        Long userId = 702L;
        User user = new User();
        user.setId(userId);
        user.setPassword(DigestUtils.md5DigestAsHex("old-pass".getBytes(StandardCharsets.UTF_8)));

        PasswordChangeDTO passwordChangeDTO = new PasswordChangeDTO();
        passwordChangeDTO.setOldPassword("old-pass");
        passwordChangeDTO.setNewPassword("new-pass");
        passwordChangeDTO.setConfirmPassword("other-pass");

        when(userMapper.selectById(userId)).thenReturn(user);

        Result<Void> result = userService.changePassword(userId, passwordChangeDTO);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldPersistDecodedImageAndReturnUrl() throws Exception {
        Long userId = 801L;
        User user = new User();
        user.setId(userId);

        when(userMapper.selectById(userId)).thenReturn(user);

        byte[] content = "avatar-bytes".getBytes(StandardCharsets.UTF_8);
        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertTrue(result.getData().startsWith("/upload/avatar/"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        Assertions.assertEquals(result.getData(), updatedUser.getAvatar());
        Assertions.assertNotNull(updatedUser.getUpdateTime());

        List<Path> files = Files.list(tempDir).toList();
        Assertions.assertEquals(1, files.size());
        Assertions.assertTrue(files.get(0).getFileName().toString().endsWith(".png"));
        Assertions.assertArrayEquals(content, Files.readAllBytes(files.get(0)));
    }

    @Test
    void updateAvatarShouldRejectPayloadLargerThanTwoMegabytes() {
        Long userId = 802L;
        User user = new User();
        user.setId(userId);
        user.setUpdateTime(LocalDateTime.now().minusDays(1));

        when(userMapper.selectById(userId)).thenReturn(user);

        byte[] content = new byte[2 * 1024 * 1024 + 1];
        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }
}
