package app.domain.service.base;

import app.domain.exceptions.NotFoundException;
import app.domain.model.base.BaseUserModel;
import app.domain.port.redis.base.BaseRedisRepository;
import app.domain.port.repository.RefreshTokenRepository;
import app.domain.port.repository.base.BaseUserRepository;
import app.domain.port.security.PasswordHasher;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64.Encoder;
import java.util.HexFormat;

import static java.util.Base64.getUrlEncoder;

/**
 * Abstract password service for password encoding and recovery. Using redis by default.
 * @param <T> - User domain model
 */

public class BasePasswordService<T extends BaseUserModel> implements PasswordService<T> {
    private final PasswordHasher passwordHasher;
    private final BaseUserRepository<T> userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BaseRedisRepository<String> redisRepository;
    private final String cacheKeyPrefix;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final Encoder base64Encoder = getUrlEncoder().withoutPadding();

    public BasePasswordService(
            BaseUserRepository<T> userRepository,
            RefreshTokenRepository refreshTokenRepository,
            BaseRedisRepository<String> redisRepository,
            PasswordHasher passwordHasher,
            String cacheKeyPrefix
    ) {

        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.redisRepository = redisRepository;
        this.passwordHasher = passwordHasher;
        this.cacheKeyPrefix = cacheKeyPrefix;
    }

    @Override
    public String encode(String password) {
        return passwordHasher.hashPassword(password);
    }

    @Override
    public Boolean validate(String rawPassword, String hashedPassword) {
        return passwordHasher.validatePassword(rawPassword, hashedPassword);
    }

    @Override
    public String generateResetToken(String email) {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String token = base64Encoder.encodeToString(randomBytes);
        String key = buildKey(token);
        redisRepository.putCache(key, email);
        return token;
    }

    @Override
    public T getUserByToken(String token) {
        String key = buildKey(token);
        String value = redisRepository.getByKeyAndDelete(key);
        return userRepository.getByEmail(value).orElseThrow(() -> new NotFoundException("Wrong reset token"));
    }

    @Override
    public void resetPassword(T user, String newPassword) {
        user.setHashedPassword(encode(newPassword));
        userRepository.save(user);
        refreshTokenRepository.deleteAllByUserId(user.getId());
    }

    private String buildKey(String token) {
        return cacheKeyPrefix + hashToken(token);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

}