package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessGroup;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-25
 */
public interface IProcessGroupService extends IService<ProcessGroup> {
    /**
     * 组列表
     *
     * @return
     */
    R<List<ProcessGroup>> queryList();

    /**
     * 新增流程分组
     *
     * @param processGroup 分组名
     * @return 添加结果
     */
    R<Object> create(ProcessGroup processGroup);

    /**
     * 上移
     *
     * @param processGroup
     * @return
     */
    R<Object> topSort(ProcessGroup processGroup);

    /**
     * 下移
     *
     * @param processGroup
     * @return
     */
    R<Object> bottomSort(ProcessGroup processGroup);

    /**
     * 修改组
     *
     * @param processGroup
     * @return
     */
    R<Object> edit(ProcessGroup processGroup);

    /**
     * 删除分组
     *
     * @param id
     * @return
     */
    R<Object> delete(String id);
}
