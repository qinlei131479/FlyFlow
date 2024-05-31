package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Dept;
import cc.flyflow.biz.entity.User;
import cc.flyflow.common.dto.R;


public interface ILocalOrgService {








    /**
     * 删除部门
     *
     * @param dept
     * @return
     */
    R delete(Dept dept);


    /**
     * 用户离职
     * @param user
     * @return
     */
    R delete(User user);

}
