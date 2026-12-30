package cn.syrena.system.service.sysuser.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.syrena.common.core.constants.HttpConstants;
import cn.syrena.common.core.domain.LoginUser;
import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.domain.vo.LoginUserVO;
import cn.syrena.common.core.enums.ResultCode;
import cn.syrena.common.core.enums.UserIdentity;
import cn.syrena.common.security.exception.ServiceExpcetion;
import cn.syrena.common.security.service.TokenService;
import cn.syrena.system.domain.sysuser.SysUser;
import cn.syrena.system.domain.sysuser.dto.SysUserSaveDTO;
import cn.syrena.system.mapper.sysuser.SysUserMapper;
import cn.syrena.system.service.sysuser.ISysUserService;
import cn.syrena.system.utils.BCryptUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RefreshScope
public class SysUserServiceImpl implements ISysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private TokenService tokenService;

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public R<String> login(String userAccount, String password) {
        // 在数据库中匹配账号密码
        // select password from tb_sys_user where user_acount = #{userAccount}
        SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .select(SysUser::getUserId,SysUser::getNickName, SysUser::getPassword)
                .eq(SysUser::getUserAccount, userAccount));

        // 判断用户是否存在
        if (sysUser == null) {
            return R.fail(ResultCode.FAILED_USER_NOT_EXISTS);
        }

        // 判断密码匹配
        if (BCryptUtils.matchesPassword(password, sysUser.getPassword())) {
            return R.ok(tokenService.createToken(sysUser.getUserId(),
                    secret,
                    UserIdentity.ADMIN.getValue(),
                    sysUser.getNickName()));
        }

        // 返回错误信息（密码不匹配，但不能让用户知道用户名存在）
        return R.fail(ResultCode.FAILED_LOGIN);
    }


    @Override
    public boolean logout(String token) {
        // 去除token的Bearer前缀
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return tokenService.deleteLoginUser(token, secret);
    }


    @Override
    public R<LoginUserVO> info(String token) {
        // 去除token的Bearer前缀
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        LoginUser loginUser = tokenService.getLoginUser(token, secret);
        if (loginUser == null) {
            return R.fail();
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setNickName(loginUser.getNickName());
        return R.ok(loginUserVO);
    }

    @Override
    public int add(SysUserSaveDTO sysUserSaveDTO) {
        List<SysUser> sysUserList = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserAccount, sysUserSaveDTO.getUserAccount()));
        // 按理里面因为为空，以为不会添加存在的用户
        if (CollectionUtil.isNotEmpty(sysUserList)) {
            throw new ServiceExpcetion(ResultCode.FAILED_USER_EXISTS);
        }
        // 将DTO转为实体
        SysUser sysUser = new SysUser();
        sysUser.setUserAccount(sysUserSaveDTO.getUserAccount());
        sysUser.setPassword(BCryptUtils.encryptPassword(sysUserSaveDTO.getUserPassword()));
        return sysUserMapper.insert(sysUser);
    }
}
