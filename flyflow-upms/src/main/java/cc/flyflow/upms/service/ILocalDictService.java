package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.Dict;
import com.mybatisflex.core.service.IService;

import java.util.List;


public interface ILocalDictService extends IService<Dict> {


    /**
     * 字典数据项表单
     *
     * @param value    字典数据项ID
     * @param typeCode
     * @return
     */
    R<Dict> getDictForm(String value, String typeCode);

    /**
     * 新增字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    R<Object> saveDict(Dict dictForm);

    /**
     * 批量保存数据
     *
     * @param dictList
     * @param typeCode
     * @return
     */
    R<Object> batchSaveDict(List<Dict> dictList, String typeCode);


    /**
     * 修改字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    R<Object> updateDict(Dict dictForm);

    /**
     * 删除字典数据项
     *
     * @param valueList 字典数据项ID，多个以英文逗号(,)分割
     * @param typeCode
     * @return
     */
    R<Object> deleteDict(List<String> valueList, String typeCode);

    /**
     * 获取字典下拉列表
     *
     * @param typeCode
     * @param keywords
     * @return
     */
    R<List<Dict>> listDictOptions(String typeCode, String keywords);

}
