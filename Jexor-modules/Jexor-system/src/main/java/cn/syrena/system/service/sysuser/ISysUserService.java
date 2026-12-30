package cn.syrena.system.service.sysuser;

import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.domain.vo.LoginUserVO;
import cn.syrena.system.domain.sysuser.dto.SysUserSaveDTO;

public interface ISysUserService {
    R<String> login(String userAccount, String password);

    boolean logout(String token);

    R<LoginUserVO> info(String token);

    int add(SysUserSaveDTO sysUserSaveDTO);
}
