package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.vo.DictQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface ILocalDictService extends IService<Dict> {


    /**
     * 字典数据项分页列表
     *
     * @param queryParams
     * @return
     */
    R<PageResultDto<Dict>> getDictPage(DictQueryVO queryParams);

    /**
     * 字典数据项表单
     *
     * @param id 字典数据项ID
     * @return
     */
    R<Dict> getDictForm(Long id);

    /**
     * 新增字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    R saveDict(Dict dictForm);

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
     * @param idsStr 字典数据项ID，多个以英文逗号(,)分割
     * @return
     */
    R deleteDict(List<String> idsStr);

    /**
     * 获取字典下拉列表
     *
     * @param typeCode
     * @return
     */
    R<List<Dict>> listDictOptions(String typeCode);

}
