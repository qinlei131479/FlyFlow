package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParamByRemote;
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
 * 业务远程请求控制器
 *
 * @author xiaoge
 */

@Tag(name = "远程请求控制器", description = "远程请求控制器")
@RestController
@RequestMapping("remote-biz")
@RequiredArgsConstructor
public class RemoteBizController {

    @Resource
    private IProcessInstanceService processInstanceService;

    /**
     * 接口调用启动流程
     * 建议限制IP地址等方式 防止被恶意调用
     *租户id和当前登录人id 放在header里传递
     * @param processInstanceParamDto
     * @return
     */
    @Operation(summary = "接口调用启动流程", description = "启动流程")
    @SneakyThrows
    @PostMapping("startProcessInstance")
    @ApiLogAnno(title = "发起流程", desc = "'通过接口发起了一个流程实例:'+#processInstanceParamDto.uniqueId", uniqueId =
            "#processInstanceParamDto" +
                    ".uniqueId")
    public R<Object> startProcessInstance(@Validated @RequestBody StartProcessInstanceParamByRemote processInstanceParamDto
                                          ) {



            //构建发起流程变量
            StartProcessInstanceParam startProcessInstanceParam = new StartProcessInstanceParam();
            startProcessInstanceParam.setUniqueId(processInstanceParamDto.getUniqueId());
            startProcessInstanceParam.setParamMap(processInstanceParamDto.getParamMap());
            startProcessInstanceParam.setIsFromRemote(true);

            return processInstanceService.startProcessInstance(startProcessInstanceParam);



    }


}
