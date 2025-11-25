package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.R;

import java.util.List;

/**
 * @className: PeopleRelationApi
 * @author: xiaoge
 * @date: 2025/9/28 22:33
 * @Version: 1.0
 * @description:
 */
public interface PeopleRelationApi {
    /**
     * 查询业务关联表的经办人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    R<List<String>> queryPeopleRelationBizHandleUserIdList(String bizCode, List<String> userIdList);

    /**
     * 查询业务关联的参与人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    R<List<String>> queryPeopleRelationBizJoinUserIdList(String bizCode, List<String> userIdList);

}
