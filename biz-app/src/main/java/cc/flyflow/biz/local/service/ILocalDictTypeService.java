package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.DictType;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface ILocalDictTypeService extends IService<DictType> {


    /**
     * 字典类型分页列表
     *
     * @param queryParams 分页查询对象
     * @return
     */
    R<List<DictType>> getDictTypePage(DictTypeQueryVO queryParams);


    /**
     * 获取字典类型表单详情
     *
     * @param code 字典类型ID
     * @return
     */
    R<DictType> getDictTypeForm(String code);

    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    R updateDictType( DictType dictTypeForm);


    /**
     * 新增字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    R saveDictType(DictType dictTypeForm);



    /**
     * 删除字典类型
     *
     * @param codeList 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    R deleteDictTypes(List<String> codeList);


}
