package com.yupi.springusercenter.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yupi.springusercenter.common.BaseResponse;
import com.yupi.springusercenter.common.ErrorCode;
import com.yupi.springusercenter.common.ResultUtils;
import com.yupi.springusercenter.exception.BussinessException;
import com.yupi.springusercenter.model.domain.User;
import com.yupi.springusercenter.model.request.UserRegisterRequest;
import com.yupi.springusercenter.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.yupi.springusercenter.constant.UserConstant.ADMIN_ROLE;
import static com.yupi.springusercenter.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户接口
 */
@RestController //适用于编写Restful枫哥的api，返回值默认为json类型。加上这个注解，所有这个类相应的数据类型都是json格式
@RequestMapping("/user")
public class UserController {


    @Resource
    private UserService userService;

    @PostMapping("/register")
    public BaseResponse<Long> userRegeister(@RequestBody UserRegisterRequest userRegisterRequest) {

        //controller层倾向于对请求参数本身的校验，不涉及业务逻辑
        //service层对业务逻辑的校验，有可能被controller层之外的层调用
        if (userRegisterRequest == null) {

//            return ResultUtils.error(ErrorCode.PARAMS_ERROR);
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        String planetCode = userRegisterRequest.getPlanetCode();
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, planetCode)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        long result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        return ResultUtils.success(result);
    }

    @PostMapping("/userLogin")
    public BaseResponse<User> userLogin(@RequestBody UserRegisterRequest userRegisterRequest, HttpServletRequest request) {

        //controller层倾向于对请求参数本身的校验，不涉及业务逻辑
        //service层对业务逻辑的校验，有可能被controller层之外的层调用
        if (userRegisterRequest == null) {

            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(user);
    }

    @PostMapping("/userLogout")
    public BaseResponse<Integer> userLogout(@RequestBody HttpServletRequest request) {

        //controller层倾向于对请求参数本身的校验，不涉及业务逻辑
        //service层对业务逻辑的校验，有可能被controller层之外的层调用
        if (request == null) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        int result = userService.userLogout(request);
        return ResultUtils.success(result);
    }
    @GetMapping("/curent")
    public BaseResponse<User> getCurrentUser(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser ==null){
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        Long id = currentUser.getId();
        // TODO 检验ID是否合法
        User user = userService.getById(id);
        User safetyUser = userService.getSafetyUser(user);
        return ResultUtils.success(safetyUser);

    }


    @GetMapping("/search")
    public BaseResponse<List<User>> searchUsers(String userName, HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(userName)) {
            queryWrapper.like("userName", userName);
        }
        List<User> list = userService.list(queryWrapper);
        List<User> collect = list.stream().map(user -> userService.getSafetyUser(user)).collect(Collectors.toList());
        return ResultUtils.success(collect);
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUsers(@RequestBody Long id, HttpServletRequest request) {
        if (isAdmin(request)) {
            throw new BussinessException(ErrorCode.NO_AUTH);
        }
        if (id <= 0) {
            throw new BussinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean b = userService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    private boolean isAdmin(HttpServletRequest request) {
        //1.鉴权 管理员查询
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        return user != null && user.getUserRole() == ADMIN_ROLE;
    }
}
