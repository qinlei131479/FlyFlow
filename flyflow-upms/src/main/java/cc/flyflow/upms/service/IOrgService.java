package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.SelectOrgTreeVo;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.dto.response.UserDetailVO;

import java.util.List;


public interface IOrgService {


    /**
     * 查询组织架构树
     *
     * @param deptId    部门id
     * @param type      只查询部门架构
     * @param showLeave 是否显示离职员工
     * @return 组织架构树数据
     */
    R<OrgSelectShowVo> getOrgTreeData(SelectOrgTreeVo selectOrgTreeVo);


    /**
     * 查询所有的组织架构 并树形显示
     *
     * @return
     */
    R< Object> getOrgTreeDataAll(String keywords, Integer status);

    /**
     * 模糊搜索用户
     *
     * @param userName 用户名/拼音/首字母
     * @return 匹配到的用户
     */
    R<List<OrgDataVo>> getOrgTreeUser(String userName);


    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    R<UserDetailVO> getUserDetail(String userId);


}
