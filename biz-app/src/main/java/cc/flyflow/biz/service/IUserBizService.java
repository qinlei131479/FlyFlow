package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.UserListQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;

import java.util.List;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface IUserBizService  {

    /**
     * 根据手机号查询租户列表
     * @param phone
     * @return
     */
    R<List<TenantDto>> queryTenantListByPhone(String phone);

    /**
     * 获取当前用户详细信息
     *
     * @return
     */
    R getCurrentUserDetail();




    /**
     * 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */
    R queryList(UserListQueryVO userListQueryVO);



}
