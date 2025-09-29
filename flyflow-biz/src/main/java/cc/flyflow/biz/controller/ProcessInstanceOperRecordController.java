package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceOperRecordService;
import cc.flyflow.biz.vo.apilog.ApiLogResultVo;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作记录日志控制器
 */

@RestController
@RequestMapping(value = {"process-instance-oper-record"})
public class ProcessInstanceOperRecordController {

    @Resource
    private IProcessInstanceOperRecordService iProcessInstanceOperRecordService;


    /**
     * 根据流程实例id查询操作记录
     *
     * @param processInstanceId
     * @return
     */
    @GetMapping("queryList")
    public R<PageResultDto<ApiLogResultVo>> queryList(String processInstanceId) {
        return iProcessInstanceOperRecordService.queryList(processInstanceId);
    }

}
