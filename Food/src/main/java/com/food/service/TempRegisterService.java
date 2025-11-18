package com.food.service;

import com.food.dto.request.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TempRegisterService {

    @Value("${otp.register.ttl}")
    private int ttl;

    private final RedisTemplate<String, Object> redis;

    private static final String PREFIX = "reg:temp:";

    public void save(RegisterRequest req) {
        String key = PREFIX + req.getEmail();
        Map<String, Object> data = new HashMap<>();
        data.put("password", req.getPassword());
        data.put("username", req.getUsername());

        redis.opsForHash().putAll(key, data);
        redis.expire(key, ttl, TimeUnit.SECONDS);
    }

    public Map<Object, Object> get(String email) {
        String key = PREFIX + email;
        return redis.opsForHash().entries(key);
    }

    public boolean exists(String email) {
        return Boolean.TRUE.equals(redis.hasKey(PREFIX + email));
    }

    public void delete(String email) {
        redis.delete(PREFIX + email);
    }
}