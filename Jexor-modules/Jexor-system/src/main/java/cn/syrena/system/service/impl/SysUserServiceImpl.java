package cn.syrena.system.service.impl;

import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.domain.enums.ResultCode;
import cn.syrena.system.controller.LoginResult;
import cn.syrena.system.domain.SysUser;
import cn.syrena.system.mapper.SysUserMapper;
import cn.syrena.system.service.ISysUserService;
import cn.syrena.system.utils.BCryptUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl implements ISysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public R<Void> login(String userAccount, String password) {
        // 在数据库中匹配账号密码
        // select password from tb_sys_user where user_acount = #{userAccount}
        SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .select(SysUser::getPassword)
                .eq(SysUser::getUserAccount, userAccount));

        // 判断用户是否存在
        if (sysUser == null) {
            return R.fail(ResultCode.FAILED_USER_NOT_EXISTS);
        }

        // 判断密码匹配
        if (BCryptUtils.matchesPassword(password, sysUser.getPassword())) {
            return R.ok();
        }

        // 返回错误信息（密码不匹配，但不能让用户知道用户名存在）
        return R.fail(ResultCode.FAILED_LOGIN);
    }
}
