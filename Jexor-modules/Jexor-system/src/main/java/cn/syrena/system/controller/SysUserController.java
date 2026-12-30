package cn.syrena.system.controller;

import cn.syrena.common.core.constants.HttpConstants;
import cn.syrena.common.core.controller.BaseController;
import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.domain.vo.LoginUserVO;
import cn.syrena.system.domain.sysuser.dto.LoginDTO;
import cn.syrena.system.domain.sysuser.dto.SysUserSaveDTO;
import cn.syrena.system.domain.sysuser.vo.SysUserVO;
import cn.syrena.system.service.sysuser.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sysUser")
@Tag(name = "管理员接口")
public class SysUserController extends BaseController {
    @Autowired
    private ISysUserService iSysUserService;

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "根据账号密码进行管理员登录")
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    public R<String> login(@RequestBody LoginDTO loginDTO) {
        return iSysUserService.login(loginDTO.getUserAccount(), loginDTO.getPassword());
    }

    // 接口地址：/system/sysUser/logout
    @DeleteMapping("/logout")
    public R<Void> logout(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return toR(iSysUserService.logout(token));
    }

    // 接口地址：/system/sysUser/info
    @GetMapping("/info")
    @Operation(summary = "当前管理员信息", description = "根据登录令牌查询当前管理员的昵称")
    @Parameters(value = {
            @Parameter(
                    name = HttpConstants.AUTHENTICATION,
                    in = ParameterIn.HEADER,
                    description = "管理员登录令牌，格式为 Bearer <token>",
                    required = true
            )
    })
    @ApiResponse(
            responseCode = "200",
            description = "业务码 1000 表示查询成功，data.nickName 为管理员昵称；业务码 2000 表示查询失败"
    )
    public R<LoginUserVO> info(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return iSysUserService.info(token);
    }

    // 管理员的增删改查

    // 增加用户
    @PostMapping("/add")
    @Operation(summary = "新增管理员", description = "根据提供的信息新增管理员")
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3101", description = "用户已存在")
    public R<Void> add(@RequestBody SysUserSaveDTO sysUserSaveDTO) {
        return toR(iSysUserService.add(sysUserSaveDTO));
    }

    // 删除用户
    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户", description = "通过用户id删除用户")
    @Parameters(value = {
            @Parameter(name = "userId", in = ParameterIn.PATH, description = "用户ID")
    })
    @ApiResponse(responseCode = "1000", description = "成功删除用户")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3101", description = "用户不存在")
    public R<Void> delete(@PathVariable Long userId) {
        return null;
    }

    // 用户详情
    @Operation(summary = "用户详情", description = "根据查询条件查询用户详情")
    @GetMapping("/detail")
    @Parameters(value = {
            @Parameter(name = "userId", in = ParameterIn.QUERY, description = "用户ID"),
            @Parameter(name = "sex", in = ParameterIn.QUERY, description = "用户性别")
    })
    @ApiResponse(responseCode = "1000", description = "成功获取用户信息")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3101", description = "用户不存在")
    public R<SysUserVO> detail(@RequestParam(required = true) Long userId,
                               @RequestParam(required = false) String sex) {
        return null;
    }
}
