package cc.flyflow.web.controller;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.DictType;
import cc.flyflow.biz.local.service.ILocalDictTypeService;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DictTypeDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping(value = {"dictType"})
public class DictTypeController {

    @Resource
    private ILocalDictTypeService localDictTypeService;


    /**
     * 字典类型分页列表
     *
     * @param queryParams 分页查询对象
     * @return
     */
    @PostMapping("pageList")
    public R<List<DictTypeDto>> getDictTypePage(@RequestBody DictTypeQueryVO queryParams) {
        return R.success(ApiStrategyFactory.getStrategy().queryDictTypeList(queryParams.getKeywords(), queryParams.getDataType()));
    }

    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict_type:edit"})
    @PutMapping("update")
    public R update(@RequestBody DictType dictTypeForm) {
        return localDictTypeService.updateDictType(dictTypeForm);
    }

    /**
     * 新增字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict_type:add"})
    @PostMapping("save")
    public R saveDictType(@RequestBody DictType dictTypeForm) {
        return localDictTypeService.saveDictType(dictTypeForm);
    }


    /**
     * 删除字典类型
     *
     * @param codeList 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    @SaCheckPermission({"sys:dict_type:delete"})
    @DeleteMapping("/delete")
    public R deleteDictTypes(@RequestBody List<String> codeList){
        return localDictTypeService.deleteDictTypes(codeList);
    }
    /**
     * 获取字典类型表单详情
     *
     * @param id 字典类型ID
     * @return
     */
    @GetMapping("detail")
    public R<DictType> getDictTypeForm(String code) {
        return localDictTypeService.getDictTypeForm(code);
    }
}
