package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.inner.api.utils.ThreadLocalAuthUtil;
import cc.flyflow.outer.api.dto.ProcessNotifyReceiveTaskDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParamByRemote;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 远程请求控制器
 *
 * @author xiaoge
 */

@Tag(name = "远程请求控制器", description = "远程请求控制器")
@RestController
@RequestMapping("remote")
@RequiredArgsConstructor
public class RemoteController {

    @Resource
    private IProcessInstanceService processInstanceService;

    /**
     * 接口调用启动流程
     * 建议限制IP地址等方式 防止被恶意调用
     *
     * @param processInstanceParamDto
     * @return
     */
    @Operation(summary = "接口调用启动流程", description = "启动流程")
    @SneakyThrows
    @PostMapping("startProcessInstance")
    @ApiLogAnno(title = "发起流程", desc = "'通过接口发起了一个流程实例:'+#processInstanceParamDto.uniqueId", uniqueId =
            "#processInstanceParamDto" +
                    ".uniqueId")
    public R<Object> startProcessInstance(@Validated @RequestBody StartProcessInstanceParamByRemote processInstanceParamDto) {

        //ip地址
        String clientIp = ThreadLocalUtil.getClientIp();

//        if(!StrUtil.equals(clientIp,"127.0.0.1")){
//            return R.fail("无权访问");
//        }

        String tenantId = StrUtil.blankToDefault(processInstanceParamDto.getTenantId(), TenantUtil.getDefaultTenantId());
        return TenantUtil.setAndReverse(tenantId, () -> {
            String startUserId = processInstanceParamDto.getStartUserId();
            //将发起人存入线程 即当前登录用户
            ThreadLocalAuthUtil.putUserId(startUserId);
            //构建发起流程变量
            StartProcessInstanceParam startProcessInstanceParam = new StartProcessInstanceParam();
            startProcessInstanceParam.setUniqueId(processInstanceParamDto.getUniqueId());
            startProcessInstanceParam.setParamMap(processInstanceParamDto.getParamMap());
            startProcessInstanceParam.setIsFromRemote(true);

            return processInstanceService.startProcessInstance(startProcessInstanceParam);

        });

    }



    /**
     *   换新接收任务--异步触发器
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */
    @Operation(summary = "换新接收任务--异步触发器", description = "换新接收任务--异步触发器")
    @ApiLogAnno(title = "异步触发器", desc = "'收到回调:'+#processNotifyReceiveTaskDto.processInstanceId",nodeId= "#processNotifyReceiveTaskDto.triggerNodeId", processInstanceId =
            "#processNotifyReceiveTaskDto.processInstanceId")
    @Lock4j(name = "AsyncTriggerNotify", keys = "#p0.processInstanceId", expire = 30000, acquireTimeout = 60000)
    @PostMapping("notifyReceiveTask")
    public R<Object> notifyReceiveTask(@Validated @RequestBody ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto) {
        return processInstanceService.notifyReceiveTask(processNotifyReceiveTaskDto);
    }

}
