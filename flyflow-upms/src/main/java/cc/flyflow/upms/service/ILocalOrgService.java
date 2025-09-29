package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.Dept;


public interface ILocalOrgService {


    /**
     * 删除部门
     *
     * @param dept
     * @return
     */
    R<Object> delete(Dept dept);


}
