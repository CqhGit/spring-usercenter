package com.yupi.springusercenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springusercenter.common.ErrorCode;
import com.yupi.springusercenter.exception.BussinessException;
import com.yupi.springusercenter.model.domain.User;
import com.yupi.springusercenter.service.UserService;
import com.yupi.springusercenter.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.yupi.springusercenter.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户服务实现类
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {
    @Resource
    UserMapper userMapper;
    /**
     * 加盐混淆密码，增加安全性
     */
    private static final String SALT = "yupi";


    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String planetCode) {

        //1.校验
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, planetCode)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"账号长度过短");
        }
        if (userPassword.length() < 8) {

            throw new BussinessException(ErrorCode.PARAMS_ERROR,"用户密码过短");
        }
        if (planetCode.length() > 5) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"星球编号过长");
        }

        //账户包含特殊字符校验
        String validPattern = "\\pP|\\pS|\\s+";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            return -1;
        }

        //密码和校验密码相同
        if (!userPassword.equals(checkPassword)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"密码不一致");
        }
        //账户不能重复，需要查询数据库的数据来对比
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        long count = this.count(queryWrapper);  //如果没有注入的话，mybatis-plus 是支持this直接操作的，这里用userMapper注入的方式是为了演示的更清晰
//        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"用户重复");
        }
        //星球编号不能重复
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("planetCode", planetCode);
        count = this.count(queryWrapper);  //如果没有注入的话，mybatis-plus 是支持this直接操作的，这里用userMapper注入的方式是为了演示的更清晰
//        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"编号重复");
        }
        //2.加密
        String newPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(newPassword);
        user.setPlanetCode(planetCode);
        log.info("newPassword", newPassword);
        boolean saveResult = this.save(user);
        if (!saveResult) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"保存错误");
        }

        return user.getId();
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {

        //1.校验
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"账号或密码为空");
        }
        if (userAccount.length() < 4) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"用户长度小于4");
        }
        if (userPassword.length() < 8) {

            throw new BussinessException(ErrorCode.PARAMS_ERROR,"密码长度小于8位");
        }

        //2.账户包含特殊字符校验
        String validPattern = "\\pP|\\pS|\\s+";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR,"账户包含特殊字符");
        }
        //3.加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        //查询数据库，判断用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = userMapper.selectOne(queryWrapper);
        //用户不存在
        if (user == null) {
            log.info("user login failed, userAccount cannot match userPassword");
            return user;
        }

        //4.记录用户的登录态
        /**
         *
         * 连接服务器端后，得到一个session状态（匿名会话），返回给前端
         * 当用户登录成功后，得到登录成功的session。并且给该session设置一些值，比如用户信息。返回给前端一个设置cookie的命令；
         * 前端接受到后端的命令后，设置cooike，保存到浏览器内
         * 前端再次请求后端，的时候（相同域名，在请求头中携带cooike去请求）
         * 后端拿到前端传来的cooike，找到对应的session
         * 后端从从session中取出基于该session存储的变量：可能是用户的登录信息、登录名、token等
         *
         *
         */
        //5.用户脱敏，隐藏敏感信息
        User safetyUser = getSafetyUser(user);

        //4.记录用户登录信息
        request.getSession().setAttribute(USER_LOGIN_STATE, safetyUser);
        return safetyUser;

        //5.返回用户信息
    }

    /**
     * 用户脱敏
     *
     * @param originUser
     * @return
     */
    @Override
    public User getSafetyUser(User originUser) {
        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUsername(originUser.getUsername());
        safetyUser.setUserAccount(originUser.getUserAccount());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setUserStatus(originUser.getUserStatus());
        safetyUser.setCreateTime(originUser.getCreateTime());
        safetyUser.setUserRole(originUser.getUserRole());
        safetyUser.setPlanetCode(originUser.getPlanetCode());
        return safetyUser;
    }

    /**
     * 请求用户注销
     *
     * @param request
     */
    @Override
    public int userLogout(HttpServletRequest request) {
        //移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return 1;
    }
}




