package cc.flyflow.upms.controller;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DictDto;
import cc.flyflow.upms.entity.Dict;
import cc.flyflow.upms.service.ILocalDictService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * @author xiaoge
 */
@RestController
@RequestMapping(value = {"dict"})
public class DictController {


    @Resource
    private ILocalDictService localDictService;


    /**
     * 新增字典类型
     *
     * @param dict 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict:add"})
    @PostMapping("save")
    public R<Object> saveDict(@RequestBody Dict dict) {
        return localDictService.saveDict(dict);
    }

    /**
     * 批量保存数据
     *
     * @param dictList
     * @param typeCode
     * @return
     */
    @PostMapping("batchSave")
    public R<Object> batchSaveDict(@RequestBody List<Dict> dictList, String typeCode) {
        return localDictService.batchSaveDict(dictList, typeCode);
    }


    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict:edit"})
    @PutMapping("update")
    public R<Object> update(@RequestBody Dict dictTypeForm) {
        return localDictService.updateDict(dictTypeForm);
    }

    /**
     * 删除字典类型
     *
     * @param valueList 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    @SaCheckPermission({"sys:dict:delete"})
    @DeleteMapping("/delete/{typeCode}")
    public R<Object> deleteDictTypes(@RequestBody List<String> valueList, @PathVariable("typeCode") String typeCode) {
        return localDictService.deleteDict(valueList, typeCode);
    }

    /**
     * 获取字典类型表单详情
     *
     * @return
     */
    @GetMapping("detail")
    public R<Dict> getDictTypeForm(String value, String typeCode) {
        return localDictService.getDictForm(value, typeCode);
    }

    /**
     * 获取字典类型表单详情
     *
     * @param typeCode 字典类型
     * @return
     */
    @GetMapping("listOptions")
    public R<List<DictDto>> listDictOptions(String typeCode, String keywords) {
        return R.success(ApiStrategyFactory.getStrategy().queryDictList(keywords, typeCode));
    }
}
