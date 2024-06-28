package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.PeopleRelationBiz;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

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
     * @param peopleRelationBiz
     * @return
     */
    R add(PeopleRelationBiz peopleRelationBiz);

    /**
     * 修改
     * @param peopleRelationBiz
     * @return
     */
    R edit(PeopleRelationBiz peopleRelationBiz);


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
    R delList(List<String> idsStr);

}
