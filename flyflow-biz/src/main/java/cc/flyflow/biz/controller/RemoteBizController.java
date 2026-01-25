package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.ICombinationGroupService;
import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.biz.service.ITaskService;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskDto;
import cc.flyflow.outer.api.dto.TaskParamDto;
import cc.flyflow.outer.api.dto.TodoTaskQueryParamDto;
import cc.flyflow.outer.api.dto.processinstance.CompleteTaskParamByRemote;
import cc.flyflow.outer.api.dto.processinstance.QueryTodoTaskListParamByRemote;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParamByRemote;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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
    @Resource
    private ITaskService taskService;

    @Resource
    private ICombinationGroupService combinationGroupService;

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


    /**
     * 完成任务
     *
     * @param completeTaskParamByRemote
     * @return
     */
    @Operation(summary = "接口调用完成任务", description = "完成任务")
    @SneakyThrows
    @PostMapping("completeTask")
    @ApiLogAnno(title = "完成任务", desc = "'通过接口完成任务:'+#completeTaskParamByRemote.taskId", taskId =
            "#completeTaskParamByRemote" +
                    ".taskId")
    public R<Object> completeTask(@Validated @RequestBody CompleteTaskParamByRemote completeTaskParamByRemote
    ) {


        //构建发起流程变量
        TaskParamDto taskParamDto = new TaskParamDto();
        taskParamDto.setTaskId(completeTaskParamByRemote.getTaskId());
        taskParamDto.setParamMap(completeTaskParamByRemote.getParamMap());
        taskParamDto.setApproveDesc(completeTaskParamByRemote.getApproveDesc());

        return taskService.completeTask(taskParamDto);


    }

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    @PostMapping("queryTodoTaskList")
    public R<Object> queryTodoTaskList(@RequestBody QueryTodoTaskListParamByRemote pageVO) {
        TodoTaskQueryParamDto todoTaskQueryParamDto = new TodoTaskQueryParamDto();
        todoTaskQueryParamDto.setPageNum(pageVO.getPageNum());
        todoTaskQueryParamDto.setPageSize(pageVO.getPageSize());
        return combinationGroupService.queryTodoTaskList(todoTaskQueryParamDto);
    }
}
