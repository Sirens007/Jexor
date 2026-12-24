package cn.syrena.common.core.domain;

import lombok.Data;

@Data
public class LoginUser {
    private Integer identity;   // 1-普通用户、2-管理员用户
}
