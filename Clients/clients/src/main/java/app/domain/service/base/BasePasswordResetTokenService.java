package app.domain.service.base;

import app.domain.exceptions.NotFoundException;
import app.domain.model.base.BaseUserModel;
import app.domain.port.repository.base.BaseUserRepository;
import app.domain.port.security.PasswordHasher;
import app.domain.port.storage.base.BaseStorageRepository;

import java.security.SecureRandom;
import java.util.Base64;

import static app.domain.util.TokenHasher.hashToken;
import static java.util.Base64.getUrlEncoder;

public class BasePasswordResetTokenService<T extends BaseUserModel> implements PasswordResetTokenService<T> {
    private final BaseUserRepository<T> userRepository;
    private final BaseStorageRepository<String> redisRepository;
    private final String cacheKeyPrefix;
    private final PasswordHasher passwordHasher;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64Encoder = getUrlEncoder().withoutPadding();

    public BasePasswordResetTokenService (
            BaseUserRepository<T> userRepository,
            BaseStorageRepository<String> redisRepository,
            String cacheKeyPrefix,
            PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.redisRepository = redisRepository;
        this.cacheKeyPrefix = cacheKeyPrefix;
        this.passwordHasher = passwordHasher;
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
        String value = redisRepository.getByKey(key);
        if (value == null) {
            throw new NotFoundException("Wrong reset token");
        }
        return userRepository.getByEmail(value).orElseThrow(() -> new NotFoundException("Wrong reset token"));
    }

    @Override
    public void resetPassword(T user, String newPassword) {
        user.setHashedPassword(passwordHasher.hash(newPassword));
        userRepository.save(user);
    }

    @Override
    public boolean consumeToken(String token) {
        String key = buildKey(token);
        return redisRepository.getByKeyAndDelete(key) != null;
    }

    private String buildKey(String token) {
        return cacheKeyPrefix + hashToken(token);
    }
}