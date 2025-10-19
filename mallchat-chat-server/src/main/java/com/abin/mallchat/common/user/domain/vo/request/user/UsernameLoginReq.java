package com.abin.mallchat.common.user.domain.vo.request.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Description: 用户名登录请求
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-06-19
 */
@Data
@ApiModel("用户名登录请求")
public class UsernameLoginReq {

    @ApiModelProperty("用户名")
    @NotBlank(message = "用户名不能为空")
    private String username;
}
