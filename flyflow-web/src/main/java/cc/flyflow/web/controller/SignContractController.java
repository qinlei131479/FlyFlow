package cc.flyflow.web.controller;

import cc.flyflow.biz.service.ISignContractService;
import cc.flyflow.biz.vo.contract.request.SignContractDto;
import cc.flyflow.biz.vo.contract.response.QuerySignContractInfo;
import cc.flyflow.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 签署接口
 */

@Tag(name = "签署接口", description = "签署接口")
@RestController
@RequestMapping(value = "signContract")
public class SignContractController {

    @Resource
    private ISignContractService signContractService;


    /**
     * 查询签署合同的信息
     *
     * @param taskId 任务id
     * @return
     */
    @Operation(summary = "查询签署合同的信息", description = "查询签署合同的信息")
    @GetMapping("querySignContractInfo")
    public R<QuerySignContractInfo> querySignContractInfo(String taskId) {
        return signContractService.querySignContractInfo(taskId);
    }

    /**
     *
     * @param signContractDto
     * @return
     */
    @PostMapping("sign")
    public R sign(@RequestBody SignContractDto signContractDto) {
        return signContractService.sign(signContractDto);
    }
}
