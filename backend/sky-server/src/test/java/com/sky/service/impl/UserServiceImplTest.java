package com.sky.service.impl;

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
import com.sky.utils.JwtUtil;
import com.sky.utils.PasswordUtil;
import com.sky.vo.UserLoginVO;
import com.sky.vo.UserVO;
import org.junit.jupiter.api.AfterEach;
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
import java.time.LocalDate;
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

    @Mock
    private AuthFailureTracker authFailureTracker;

    @TempDir
    Path tempDir;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        ReflectionTestUtils.setField(userService, "userMapper", userMapper);
        ReflectionTestUtils.setField(userService, "authFailureTracker", authFailureTracker);
        ReflectionTestUtils.setField(userService, "uploadPath", tempDir.toString());
        ReflectionTestUtils.setField(userService, "uploadUrlPrefix", "/upload/avatar");
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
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
        Assertions.assertTrue(PasswordUtil.matches("plain-pass", savedUser.getPassword()));
        Assertions.assertFalse(PasswordUtil.needsUpgrade(savedUser.getPassword()));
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
    void registerShouldThrowWhenPhoneAlreadyExists() {
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("fresh-user");
        registerDTO.setPassword("plain-pass");
        registerDTO.setPhone("13800000002");

        when(userMapper.selectOne(any())).thenReturn(null).thenReturn(new User());

        Assertions.assertThrows(BaseException.class, () -> userService.register(registerDTO));
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void loginShouldUpgradeLegacyPasswordAndReturnToken() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("13800000003");
        loginDTO.setPassword("plain-pass");

        User persistedUser = buildUser(901L, "login-user");
        persistedUser.setPhone("13800000003");
        persistedUser.setPassword(md5("plain-pass"));
        persistedUser.setStatus(StatusConstant.ENABLE);
        persistedUser.setLevel(StatusConstant.USER_LEVEL_GOLD);

        when(userMapper.selectOne(any())).thenReturn(persistedUser);

        UserLoginVO result = userService.login(loginDTO);

        Assertions.assertEquals(901L, result.getId());
        Assertions.assertEquals("login-user", result.getUsername());
        Assertions.assertEquals("Login User", result.getNickname());
        Assertions.assertEquals(StatusConstant.USER_LEVEL_GOLD, result.getLevel());
        Assertions.assertNotNull(result.getToken());
        Assertions.assertEquals("user", JwtUtil.getRole(result.getToken()));
        verify(authFailureTracker).assertNotLocked("user", "13800000003");
        verify(authFailureTracker).recordSuccess("user", "13800000003");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        Assertions.assertNotNull(userCaptor.getValue().getLastLoginTime());
        Assertions.assertTrue(PasswordUtil.matches("plain-pass", userCaptor.getValue().getPassword()));
        Assertions.assertFalse(PasswordUtil.needsUpgrade(userCaptor.getValue().getPassword()));
    }

    @Test
    void loginShouldKeepModernPasswordHashWithoutRehashing() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("modern-user");
        loginDTO.setPassword("plain-pass");

        User persistedUser = buildUser(912L, "modern-user");
        String hashedPassword = PasswordUtil.hashPassword("plain-pass");
        persistedUser.setPassword(hashedPassword);
        persistedUser.setStatus(StatusConstant.ENABLE);

        when(userMapper.selectOne(any())).thenReturn(persistedUser);

        UserLoginVO result = userService.login(loginDTO);

        Assertions.assertEquals(912L, result.getId());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        Assertions.assertEquals(hashedPassword, userCaptor.getValue().getPassword());
    }

    @Test
    void loginShouldThrowWhenAccountNotFound() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("missing");
        loginDTO.setPassword("plain-pass");

        when(userMapper.selectOne(any())).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userService.login(loginDTO));
        verify(authFailureTracker).assertNotLocked("user", "missing");
        verify(authFailureTracker).recordFailure("user", "missing");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void loginShouldThrowWhenPasswordWrong() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("existing");
        loginDTO.setPassword("plain-pass");

        User persistedUser = buildUser(902L, "existing");
        persistedUser.setPassword(md5("other-pass"));
        persistedUser.setStatus(StatusConstant.ENABLE);

        when(userMapper.selectOne(any())).thenReturn(persistedUser);

        Assertions.assertThrows(BaseException.class, () -> userService.login(loginDTO));
        verify(authFailureTracker).assertNotLocked("user", "existing");
        verify(authFailureTracker).recordFailure("user", "existing");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void loginShouldThrowWhenAccountDisabled() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("disabled");
        loginDTO.setPassword("plain-pass");

        User persistedUser = buildUser(903L, "disabled");
        persistedUser.setPassword(md5("plain-pass"));
        persistedUser.setStatus(StatusConstant.DISABLE);

        when(userMapper.selectOne(any())).thenReturn(persistedUser);

        Assertions.assertThrows(BaseException.class, () -> userService.login(loginDTO));
        verify(authFailureTracker).assertNotLocked("user", "disabled");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void getCurrentUserInfoShouldCopyPersistedFields() {
        Long userId = 904L;
        BaseContext.setCurrentId(userId);
        User persistedUser = buildUser(userId, "profile-user");
        persistedUser.setEmail("profile@example.com");
        persistedUser.setGender(1);
        persistedUser.setBirthday(LocalDate.of(1998, 6, 1));

        when(userMapper.selectById(userId)).thenReturn(persistedUser);

        UserVO result = userService.getUserInfo();

        Assertions.assertEquals(userId, result.getId());
        Assertions.assertEquals("profile-user", result.getUsername());
        Assertions.assertEquals("profile@example.com", result.getEmail());
        Assertions.assertEquals(1, result.getGender());
        Assertions.assertEquals(LocalDate.of(1998, 6, 1), result.getBirthday());
    }

    @Test
    void getCurrentUserInfoShouldThrowWhenUserMissing() {
        Long userId = 905L;
        BaseContext.setCurrentId(userId);
        when(userMapper.selectById(userId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userService.getUserInfo());
    }

    @Test
    void updateCurrentUserInfoShouldPersistSubmittedFields() {
        Long userId = 906L;
        BaseContext.setCurrentId(userId);
        User persistedUser = buildUser(userId, "current-user");
        when(userMapper.selectById(userId)).thenReturn(persistedUser);

        UserVO update = new UserVO();
        update.setNickname("Updated Nick");
        update.setAvatar("/avatar/new.png");
        update.setEmail("updated@example.com");
        update.setGender(2);
        update.setBirthday(LocalDate.of(2000, 1, 2));

        userService.updateUserInfo(update);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        Assertions.assertEquals("Updated Nick", updatedUser.getNickname());
        Assertions.assertEquals("/avatar/new.png", updatedUser.getAvatar());
        Assertions.assertEquals("updated@example.com", updatedUser.getEmail());
        Assertions.assertEquals(2, updatedUser.getGender());
        Assertions.assertEquals(LocalDate.of(2000, 1, 2), updatedUser.getBirthday());
        Assertions.assertNotNull(updatedUser.getUpdateTime());
    }

    @Test
    void updateCurrentUserInfoShouldThrowWhenUserMissing() {
        Long userId = 907L;
        BaseContext.setCurrentId(userId);
        when(userMapper.selectById(userId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userService.updateUserInfo(new UserVO()));
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void getUserInfoByIdShouldReturnSuccessWhenUserExists() {
        Long userId = 908L;
        User persistedUser = buildUser(userId, "query-user");
        when(userMapper.selectById(userId)).thenReturn(persistedUser);

        Result<UserVO> result = userService.getUserInfo(userId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("query-user", result.getData().getUsername());
    }

    @Test
    void getUserInfoByIdShouldReturnErrorWhenMissing() {
        Long userId = 909L;
        when(userMapper.selectById(userId)).thenReturn(null);

        Result<UserVO> result = userService.getUserInfo(userId);

        Assertions.assertEquals(500, result.getCode());
        Assertions.assertNull(result.getData());
    }

    @Test
    void updateUserInfoByIdShouldOnlyOverwriteNonNullFields() {
        Long userId = 910L;
        User persistedUser = buildUser(userId, "patch-user");
        persistedUser.setPhone("13800000010");
        persistedUser.setAvatar("/avatar/original.png");
        when(userMapper.selectById(userId)).thenReturn(persistedUser);

        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setNickname("Patched");
        updateDTO.setGender(0);

        Result<Void> result = userService.updateUserInfo(userId, updateDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        Assertions.assertEquals("Patched", updatedUser.getNickname());
        Assertions.assertEquals("/avatar/original.png", updatedUser.getAvatar());
        Assertions.assertEquals("13800000010", updatedUser.getPhone());
        Assertions.assertEquals(0, updatedUser.getGender());
        Assertions.assertNotNull(updatedUser.getUpdateTime());
    }

    @Test
    void updateUserInfoByIdShouldOverwriteAvatarAndPhoneWhenProvided() {
        Long userId = 9101L;
        User persistedUser = buildUser(userId, "patch-user-avatar");
        persistedUser.setNickname("Original Nick");
        persistedUser.setPhone("13800000011");
        persistedUser.setAvatar("/avatar/original.png");
        persistedUser.setGender(1);
        when(userMapper.selectById(userId)).thenReturn(persistedUser);

        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setAvatar("/avatar/replaced.png");
        updateDTO.setPhone("13900000011");

        Result<Void> result = userService.updateUserInfo(userId, updateDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        Assertions.assertEquals("Original Nick", updatedUser.getNickname());
        Assertions.assertEquals("/avatar/replaced.png", updatedUser.getAvatar());
        Assertions.assertEquals("13900000011", updatedUser.getPhone());
        Assertions.assertEquals(1, updatedUser.getGender());
        Assertions.assertNotNull(updatedUser.getUpdateTime());
    }

    @Test
    void updateUserInfoByIdShouldReturnErrorWhenMissing() {
        Long userId = 911L;
        when(userMapper.selectById(userId)).thenReturn(null);

        Result<Void> result = userService.updateUserInfo(userId, new UserUpdateDTO());

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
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
        Assertions.assertTrue(PasswordUtil.matches("new-pass", updatedUser.getPassword()));
        Assertions.assertFalse(PasswordUtil.needsUpgrade(updatedUser.getPassword()));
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
    void changePasswordShouldReturnErrorWhenUserMissing() {
        Long userId = 703L;
        when(userMapper.selectById(userId)).thenReturn(null);

        PasswordChangeDTO passwordChangeDTO = new PasswordChangeDTO();
        passwordChangeDTO.setOldPassword("old-pass");
        passwordChangeDTO.setNewPassword("new-pass");
        passwordChangeDTO.setConfirmPassword("new-pass");

        Result<Void> result = userService.changePassword(userId, passwordChangeDTO);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void changePasswordShouldReturnErrorWhenOldPasswordWrong() {
        Long userId = 704L;
        User user = new User();
        user.setId(userId);
        user.setPassword(md5("old-pass"));

        PasswordChangeDTO passwordChangeDTO = new PasswordChangeDTO();
        passwordChangeDTO.setOldPassword("wrong-pass");
        passwordChangeDTO.setNewPassword("new-pass");
        passwordChangeDTO.setConfirmPassword("new-pass");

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

        byte[] content = pngBytes();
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

    @Test
    void updateAvatarShouldReturnErrorWhenUserMissing() {
        Long userId = 803L;
        when(userMapper.selectById(userId)).thenReturn(null);

        Result<String> result = userService.updateAvatar(userId, "data:image/png;base64,QQ==");

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectBlankPayload() {
        Long userId = 804L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Result<String> result = userService.updateAvatar(userId, "   ");

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldAcceptJpegDataUri() throws Exception {
        Long userId = 8041L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user-jpeg"));

        byte[] content = jpegBytes();
        String base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(200, result.getCode());
        List<Path> files = Files.list(tempDir).toList();
        Assertions.assertEquals(1, files.size());
        Assertions.assertTrue(files.get(0).getFileName().toString().endsWith(".jpg"));
        Assertions.assertArrayEquals(content, Files.readAllBytes(files.get(0)));
    }

    @Test
    void updateAvatarShouldAcceptJpgDataUriAlias() throws Exception {
        Long userId = 80411L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user-jpg"));

        byte[] content = jpegBytes();
        String base64Image = "data:image/jpg;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(200, result.getCode());
        List<Path> files = Files.list(tempDir).toList();
        Assertions.assertEquals(1, files.size());
        Assertions.assertTrue(files.get(0).getFileName().toString().endsWith(".jpg"));
        Assertions.assertArrayEquals(content, Files.readAllBytes(files.get(0)));
    }

    @Test
    void updateAvatarShouldAcceptWebpDataUri() throws Exception {
        Long userId = 8042L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user-webp"));

        byte[] content = webpBytes();
        String base64Image = "data:image/webp;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(200, result.getCode());
        List<Path> files = Files.list(tempDir).toList();
        Assertions.assertEquals(1, files.size());
        Assertions.assertTrue(files.get(0).getFileName().toString().endsWith(".webp"));
        Assertions.assertArrayEquals(content, Files.readAllBytes(files.get(0)));
    }

    @Test
    void updateAvatarShouldAcceptGifDataUri() throws Exception {
        Long userId = 8043L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user-gif"));

        byte[] content = gifBytes();
        String base64Image = "data:image/gif;base64," + Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(200, result.getCode());
        List<Path> files = Files.list(tempDir).toList();
        Assertions.assertEquals(1, files.size());
        Assertions.assertTrue(files.get(0).getFileName().toString().endsWith(".gif"));
        Assertions.assertArrayEquals(content, Files.readAllBytes(files.get(0)));
    }

    @Test
    void updateAvatarShouldRejectPlainBase64WithoutDataUrl() {
        Long userId = 805L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        byte[] content = pngBytes();
        String base64Image = Base64.getEncoder().encodeToString(content);

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectMalformedDataUriWithoutComma() {
        Long userId = 806L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Result<String> result = userService.updateAvatar(userId, "data:image/png;base64");

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectNonBase64DataUri() {
        Long userId = 807L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Result<String> result = userService.updateAvatar(userId, "data:image/png,raw-content");

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectUnsupportedMimeType() {
        Long userId = 808L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Result<String> result = userService.updateAvatar(
                userId,
                "data:image/bmp;base64," + Base64.getEncoder().encodeToString("avatar".getBytes(StandardCharsets.UTF_8))
        );

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectDecodedEmptyContent() {
        Long userId = 809L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Result<String> result = userService.updateAvatar(userId, "data:image/png;base64,");

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldRejectSignatureMismatch() {
        Long userId = 8091L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(jpegBytes());

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateAvatarShouldReturnErrorWhenFileWriteFails() throws Exception {
        Long userId = 810L;
        when(userMapper.selectById(userId)).thenReturn(buildUser(userId, "avatar-user"));

        Path blockedPath = tempDir.resolve("blocked.txt");
        Files.writeString(blockedPath, "not-a-directory");
        ReflectionTestUtils.setField(userService, "uploadPath", blockedPath.toString());

        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(pngBytes());

        Result<String> result = userService.updateAvatar(userId, base64Image);

        Assertions.assertEquals(500, result.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    private User buildUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setNickname("Login User");
        user.setAvatar("/avatar/original.png");
        user.setStatus(StatusConstant.ENABLE);
        user.setLevel(StatusConstant.USER_LEVEL_NORMAL);
        user.setUpdateTime(LocalDateTime.now().minusDays(1));
        return user;
    }

    private byte[] pngBytes() {
        return new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
    }

    private byte[] jpegBytes() {
        return new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
    }

    private byte[] webpBytes() {
        return new byte[]{0x52, 0x49, 0x46, 0x46, 0x00, 0x00, 0x00, 0x00, 0x57, 0x45, 0x42, 0x50, 0x56};
    }

    private byte[] gifBytes() {
        return "GIF89a-avatar".getBytes(StandardCharsets.US_ASCII);
    }

    private String md5(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }
}
