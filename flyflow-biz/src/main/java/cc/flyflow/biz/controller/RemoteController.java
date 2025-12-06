package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.inner.api.api.core.ProcessInstanceApi;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.outer.api.dto.ProcessNotifyReceiveTaskDto;
import cc.flyflow.outer.api.dto.R;
import com.baomidou.lock.annotation.Lock4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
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

    @Resource
    private ProcessInstanceApi processInstanceApi;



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

    /**
     * 渲染流程实例图片
     * @param processInstanceId
     * @param response
     */
//    @NotWriteLogAnno(excludeAll = true)
//    @GetMapping("renderImg")
//    @SneakyThrows
//    public void renderImg(String processInstanceId, HttpServletResponse response) {
//        R<byte[]> r = processInstanceApi.renderImage(processInstanceId);
//        IoUtil.write(response.getOutputStream(),true,r.getData());
//    }

}
