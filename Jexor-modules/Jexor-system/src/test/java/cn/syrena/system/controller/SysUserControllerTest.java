package cn.syrena.system.controller;

import cn.syrena.system.domain.sysuser.dto.LoginDTO;
import org.junit.Test;

public class SysUserControllerTest {

    @Test
    public void loginShouldSucceed() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUserAccount("admin");
        loginDTO.setPassword("123456");
    }
}