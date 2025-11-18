package cc.flyflow.outer.api.sync.api.third;

import cc.flyflow.outer.api.dto.third.DeptDto;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 20:52
 */
public interface DeptApi {

    /**
     * 查询子级部门列表
     *
     * @param parentId
     * @return
     */
    List<DeptDto> queryDeptList(String parentId);

    /**
     * 查询部门详细数据
     *
     * @param id
     * @return
     */
    DeptDto queryDetail(String id);
}
