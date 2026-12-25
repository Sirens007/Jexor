package cn.syrena.common.security.exception;

import cn.syrena.common.core.enums.ResultCode;
import lombok.Getter;

@Getter
public class ServiceExpcetion extends RuntimeException {

    private ResultCode resultCode;

    public ServiceExpcetion(ResultCode resultCode) {
        this.resultCode = resultCode;
    }
}
