package com.abin.mallchat.common.user.domain.vo.response.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description: 用户名登录响应
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-06-19
 */
@Data
@ApiModel("用户名登录响应")
public class UsernameLoginResp {

    @ApiModelProperty("token")
    private String token;

    @ApiModelProperty("用户ID")
    private Long uid;
}
