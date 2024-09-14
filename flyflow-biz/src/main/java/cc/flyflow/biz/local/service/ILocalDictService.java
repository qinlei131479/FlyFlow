package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface ILocalDictService extends IService<Dict> {



    /**
     * 字典数据项表单
     *
     * @param value 字典数据项ID
     * @return
     */
    R<Dict> getDictForm(String value);

    /**
     * 新增字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    R saveDict(Dict dictForm);

    /**
     * 批量保存数据
     *
     * @param dictList
     * @param typeCode
     * @return
     */
    R batchSaveDict(List<Dict> dictList,String typeCode);


    /**
     * 修改字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    R updateDict(Dict dictForm);
    /**
     * 删除字典数据项
     *
     * @param valueList 字典数据项ID，多个以英文逗号(,)分割
     * @return
     */
    R deleteDict(List<String> valueList);

    /**
     * 获取字典下拉列表
     *
     * @param typeCode
     * @param keywords
     * @return
     */
    R<List<Dict>> listDictOptions(String typeCode,String keywords);

}
