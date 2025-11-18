package com.food.helper;

import com.food.entity.User;
import org.springframework.security.core.context.SecurityContextHolder;

public class getCurrentUser {
    public static User getCurrentUser(){
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

    }
}
