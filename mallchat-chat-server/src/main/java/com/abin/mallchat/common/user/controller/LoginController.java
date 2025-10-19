package com.abin.mallchat.common.user.controller;

import com.abin.mallchat.common.common.domain.vo.response.ApiResult;
import com.abin.mallchat.common.user.domain.vo.request.user.UsernameLoginReq;
import com.abin.mallchat.common.user.domain.vo.response.user.UsernameLoginResp;
import com.abin.mallchat.common.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * Description: 登录控制器
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-06-19
 */
@RestController
@RequestMapping("/capi")
@Api(tags = "登录相关接口")
public class LoginController {
    @Autowired
    private UserService userService;

    @PostMapping("/username/public/login")
    @ApiOperation("用户名登录")
    public ApiResult<UsernameLoginResp> loginByUsername(@Valid @RequestBody UsernameLoginReq req) {
        return ApiResult.success(userService.loginByUsername(req.getUsername()));
    }
}
