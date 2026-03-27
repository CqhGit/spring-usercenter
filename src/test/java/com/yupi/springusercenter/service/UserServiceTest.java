package com.yupi.springusercenter.service;

import java.util.Date;

import com.yupi.springusercenter.model.domain.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试
 */
@SpringBootTest
class UserServiceTest {


    @Resource
    UserService userService;

    @Test
    void testAddUser() {
        User user = new User();
        user.setUsername("dogYupi");
        user.setUserAccount("123");
        user.setAvatarUrl("https://www.codefather.cn/_next/image?url=%2Fimages%2Flogo.png&w=256&q=75");
        user.setGender(0);
        user.setUserPassword("xxx");
        user.setPhone("123");
        user.setEmail("456");
        boolean result = userService.save(user);
        System.out.println(user.getId());
        Assertions.assertTrue(result);

    }

    @Test
    void userRegister() {

        String userName = "yupi";
        String userAccount = "yupi";
        String userPassword = "12345678";
        String checkPassword = "12345678";
        String planecCode = "1";
//        String avatorUrl ="https://www.codefather.cn/_next/image?url=%2Fimages%2Flogo.png&w=256&q=75";

        long result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//
//        userAccount = "yu";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//        userAccount = "yupi";
//        userPassword = "s";
//
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//
//        userAccount = "yu pi";
//        userPassword = "12345678";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//        checkPassword = "123456789";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//        userAccount = "dogYupi";
//        checkPassword = "12345678";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//        userAccount = "yupi";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
//        userAccount = "yupiadmin";
//        checkPassword = "12345678";
//        result = userService.userRegister(userAccount, userPassword, checkPassword,planecCode);
//        Assertions.assertEquals(-1, result);
    }
}