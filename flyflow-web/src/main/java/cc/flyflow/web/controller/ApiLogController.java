package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IApiLogService;
import cc.flyflow.biz.vo.apilog.ApiLogResultVo;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * api日志控制器
 */

@RestController
@RequestMapping(value = {"api-log"})
public class ApiLogController {

    @Resource
    private IApiLogService apiLogService;


    /**
     * 查询日志列表
     * @param pageQueryDto
     * @return
     */
    @PostMapping("queryList")
    public R<PageResultDto<ApiLogResultVo>> queryList(@RequestBody PageQueryDto pageQueryDto){
        return apiLogService.queryList(pageQueryDto);
    }

}
