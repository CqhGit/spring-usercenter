package com.yupi.springusercenter.service;

import com.yupi.springusercenter.model.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;

/**
 * @author v_cqhgchi
 * @description 一般是写业务逻辑
 * @createDate 2026-03-06 17:31:44
 */
public interface UserService extends IService<User> {


    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @param planetCode 星球编号
     * @return 新用户id
     */

    long userRegister(String userAccount, String userPassword, String checkPassword,String planetCode);


    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    User getSafetyUser(User originUser);

    int userLogout(HttpServletRequest request);
}
