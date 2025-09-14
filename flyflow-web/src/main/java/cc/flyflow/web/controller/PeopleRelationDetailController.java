package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IPeopleRelationDetailService;
import cc.flyflow.common.dto.CreatePeopleRelationDetailDto;
import cc.flyflow.common.dto.EditPeopleRelationDetailDto;
import cc.flyflow.common.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping(value = {"peopleRelationDetail"})
public class PeopleRelationDetailController {

    @Resource
    private IPeopleRelationDetailService peopleRelationDetailService;


    /**
     * 新增
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_detail:add"})
    @PostMapping("add")
    public R add(@RequestBody CreatePeopleRelationDetailDto peopleRelationDetailParamDto) {
        return peopleRelationDetailService.add(peopleRelationDetailParamDto);
    }

    /**
     * 修改
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_detail:edit"})
    @PutMapping("edit")
    public R edit(@RequestBody EditPeopleRelationDetailDto peopleRelationDetailParamDto) {
        return peopleRelationDetailService.edit(peopleRelationDetailParamDto);
    }

    /**
     * 查询详细数据
     *
     * @param bizCode
     * @param mainCode
     * @return
     */
    @GetMapping("queryDetail")
    public R<CreatePeopleRelationDetailDto> queryDetail(String bizCode, String mainCode) {
        return peopleRelationDetailService.queryDetail(bizCode, mainCode);
    }

    /**
     * 删除人员关系
     * @param bizCode
     * @param mainCodeList
     * @return
     */
    @SaCheckPermission({"sys:people_relation_detail:delete"})
    @DeleteMapping("delete")
    public R delete(String bizCode,@RequestBody List<String> mainCodeList){
        return peopleRelationDetailService.delete(bizCode, mainCodeList);
    }

}
