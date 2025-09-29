package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationBiz;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface IPeopleRelationBizService extends IService<PeopleRelationBiz> {

    /**
     * 列表
     *
     * @return
     */
    R<List<PeopleRelationBiz>> queryList();

    /**
     * 新增
     *
     * @param peopleRelationBiz
     * @return
     */
    R<Object> add(PeopleRelationBiz peopleRelationBiz);

    /**
     * 修改
     *
     * @param peopleRelationBiz
     * @return
     */
    R<Object> edit(PeopleRelationBiz peopleRelationBiz);


    /**
     * 获取单条业务数据
     *
     * @param code 编码
     * @return
     */
    R<PeopleRelationBiz> getOne(String code);


    /**
     * 删除
     *
     * @param idsStr
     * @return
     */
    R<Object> delList(List<String> idsStr);

}
