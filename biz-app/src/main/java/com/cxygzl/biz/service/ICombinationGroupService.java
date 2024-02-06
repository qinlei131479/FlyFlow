package com.cxygzl.biz.service;


import com.cxygzl.biz.vo.FormGroupVo;
import com.cxygzl.common.dto.R;

import java.util.List;

/**
 * 聚合接口
 */
public interface ICombinationGroupService {

    /**
     * 查询表单组包含流程
     *
     * @return 表单组数据
     */
    R<List<FormGroupVo>> listGroupWithProcess(Boolean hidden);

    /**
     * 查询流程组和主流程
     * @return
     */
    R<List<FormGroupVo>> listGroupWithProcessMain();

    /**
     * 查询所有我可以发起的表单组
     *
     * @return
     */
    R<List<FormGroupVo>> listCurrentUserStartGroup( );

    /**
     * 删除主流程
     * @param uniqueId
     * @return
     */
    R deleteProcessMain(String uniqueId);
    /**
     * 清理所有流程
     * @param uniqueId 流程唯一id
     * @return 成功或者失败
     */
    R clear(String uniqueId);

}
