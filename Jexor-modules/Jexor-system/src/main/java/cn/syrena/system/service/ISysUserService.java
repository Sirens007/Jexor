package cn.syrena.system.service;

import cn.syrena.common.core.domain.R;

public interface ISysUserService {
    R<Void> login(String userAccount, String password);
}
