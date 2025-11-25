package cc.flyflow.plugins.contract.controller;

import cc.flyflow.plugins.contract.dto.request.SignContractDto;
import cc.flyflow.plugins.contract.dto.response.QuerySignContractInfo;
import cc.flyflow.plugins.contract.service.ISignContractService;
import cc.flyflow.outer.api.dto.R;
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
    public R<Object> sign(@RequestBody SignContractDto signContractDto) {
        return signContractService.sign(signContractDto);
    }
}
