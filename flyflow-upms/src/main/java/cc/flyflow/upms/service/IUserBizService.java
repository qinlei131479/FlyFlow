package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TenantDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.dto.request.UserListQueryVO;
import cc.flyflow.upms.dto.response.CurrentUserDetail;
import cc.flyflow.upms.dto.response.UserListDto;

import java.util.List;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface IUserBizService {

    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    R<List<TenantDto>> queryTenantListByPhone(String phone);

    /**
     * 获取当前用户详细信息
     *
     * @return
     */
    R<CurrentUserDetail> getCurrentUserDetail();


    /**
     * 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */
    R<PageResultDto<UserListDto>> queryList(UserListQueryVO userListQueryVO);


}
