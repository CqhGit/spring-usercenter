package com.yupi.springusercenter.model.request;

import java.io.Serializable;

/**
 *
 *
 * 用户登录请求体
 */
public class UserLoginRequest implements Serializable {


    private static final long serialVersionUID = -6506345055918698498L;

    private String userAccount;
    private String userPassword;
}
