package cn.syrena.system.test;

import cn.syrena.common.redis.service.RedisService;
import cn.syrena.system.domain.sysuser.SysUser;
import cn.syrena.system.test.domain.ValidationDTO;
import cn.syrena.system.test.service.ITestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {

    @Autowired
    private ITestService testService;
    @Autowired
    private RedisService redisService;

    @GetMapping("/list")
    public List<?> list() {
        return testService.list();
    }

    @GetMapping("/add")
    public String add() {
        return testService.add();
    }

    @GetMapping("/redisAddAndGet")
    public String redisAddAndGet() {
        SysUser sysUser = new SysUser();
        sysUser.setUserAccount("redisTest");
        redisService.setCacheObject("u", sysUser);

        SysUser user = redisService.getCacheObject("u", SysUser.class);
        return user.toString();
    }

    @GetMapping("/log")
    public String log() {
        System.out.println("我是system服务");
        log.info("我是system服务info日志");
        log.error("我是system服务error日志");
        return "我是system服务";
    }

    @GetMapping("/validation")
    public String validation(@Validated ValidationDTO validationDTO) {
        return "参数测试";
    }
}
