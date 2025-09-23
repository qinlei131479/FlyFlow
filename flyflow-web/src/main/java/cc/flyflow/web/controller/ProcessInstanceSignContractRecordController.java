package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.ProcessInstanceSignContractRecord;
import cc.flyflow.biz.service.IProcessInstanceSignContractRecordService;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 签署合同控制器
 */
@RestController
@RequestMapping(value = {"processInstanceSignContractRecord"})
public class ProcessInstanceSignContractRecordController {


    @Resource
    private IProcessInstanceSignContractRecordService processInstanceSignContractRecordService;


    /**
     * 查询列表
     * @param pageQueryDto
     * @return
     */
    @PostMapping("queryList")
    public R<PageResultDto<ProcessInstanceSignContractRecord>> queryList(@RequestBody PageQueryDto pageQueryDto){
        return processInstanceSignContractRecordService.queryList(pageQueryDto);
    }



}
