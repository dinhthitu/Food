package com.food.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;
import java.util.Random;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailService {

    final JavaMailSender javaMailSender;
    final RedisTemplate<String, Object> redis;

    static final String ALPHA_NUMERIC = "ABCDEFGHIKLMNOPQRSTUVXYZ0123456789";
    static final int OTP_LENGTH = 6;
    static final Random RANDOM = new Random();

    @Value("${spring.mail.username}")
    String sender;

    @Value("${otp.expire.seconds}")
    int otpTtl;



    public String generateOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(ALPHA_NUMERIC.charAt(RANDOM.nextInt(ALPHA_NUMERIC.length())));
        }
        return otp.toString();
    }

    public void sendOtp(String email) {
        String otp = generateOtp();
        String key = "otp:" + email;
        redis.opsForValue().set(key, otp, otpTtl, TimeUnit.SECONDS);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(email);
        message.setSubject("Food Platform - Confirmation code");
        message.setText(String.format("""
                Dear,

                Your account confirmation code is:

                %s

                This code will be valid in 5 minutes.
                PLease ignore this email if it is not your request.

                Best regrad,
                Supporter Team
                """, otp));
        javaMailSender.send(message);
    }

    public boolean verifyOtp(String email, String otp) {
        String key = "otp:" + email;
        String value = (String) redis.opsForValue().get(key);
        if (value != null && value.equals(otp)) {
            redis.delete(key);
            return true;
        }
        return false;
    }
}
