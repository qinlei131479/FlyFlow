package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.local.service.ILocalDictTypeService;
import cc.flyflow.biz.vo.DictQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping(value = {"dict"})
public class DictController {

    @Resource
    private ILocalDictTypeService localDictTypeService;


    @Resource
    private ILocalDictService localDictService;


    /**
     * 字典类型分页列表
     *
     * @param queryParams 分页查询对象
     * @return
     */
    @PostMapping("pageList")
    public R<PageResultDto<Dict>> getDictTypePage(@RequestBody DictQueryVO queryParams) {
        return localDictService.getDictPage(queryParams);
    }


    /**
     * 新增字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict:add"})
    @PostMapping("save")
    public R saveDictType(@RequestBody Dict dictTypeForm) {
        return localDictService.saveDict(dictTypeForm);
    }

    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @SaCheckPermission({"sys:dict:edit"})
    @PutMapping("update")
    public R update(@RequestBody Dict dictTypeForm) {
        return localDictService.updateDict(dictTypeForm);
    }

    /**
     * 删除字典类型
     *
     * @param idsStr 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    @SaCheckPermission({"sys:dict:delete"})
    @DeleteMapping("/delete/{idsStr}")
    public R deleteDictTypes(@PathVariable("idsStr") String idsStr){
        return localDictService.deleteDict(idsStr);
    }
    /**
     * 获取字典类型表单详情
     *
     * @param id 字典类型ID
     * @return
     */
    @GetMapping("detail")
    public R<Dict> getDictTypeForm(Long id) {
        return localDictService.getDictForm(id);
    }
    /**
     * 获取字典类型表单详情
     *
     * @param typeCode 字典类型
     * @return
     */
    @GetMapping("listOptions")
    public R<List<Dict>> listDictOptions(String typeCode) {
        return localDictService.listDictOptions(typeCode);
    }
}
