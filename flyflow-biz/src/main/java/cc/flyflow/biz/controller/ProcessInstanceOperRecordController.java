package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceOperRecordService;
import cc.flyflow.biz.vo.apilog.ProcessInstanceOperRecordResultVO;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.outer.api.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 操作记录日志控制器
 * @author xiaoge
 */

@Tag(name = "操作记录日志控制器", description = "操作记录日志控制器")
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
    @WebResponseEncrypt
    @Operation(summary = "根据流程实例id查询操作记录", description = "根据流程实例id查询操作记录")
    @GetMapping("queryList")
    public R<List<ProcessInstanceOperRecordResultVO>> queryList(String processInstanceId) {
        return iProcessInstanceOperRecordService.queryList(processInstanceId);
    }

}
