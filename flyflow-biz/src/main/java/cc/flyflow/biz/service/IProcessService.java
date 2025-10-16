package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.vo.ProcessVO;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-25
 */
public interface IProcessService extends IService<Process> {


    /**
     * 获取详细数据
     *
     * @param flowId
     * @return
     */
    R<ProcessVO> getDetail(String flowId);

    /**
     * 根据流程唯一标识查询流程列表
     *
     * @param uniqueId
     * @param pageQueryDto
     * @return
     */
    R<PageResultDto<ProcessVO>> getListByUniqueId(String uniqueId, PageQueryDto pageQueryDto);

    /**
     * 设置主流程
     *
     * @param flowId
     * @return
     */
    R<Object> setMainProcess(String flowId);

    Process getByFlowId(String flowId);

    Process getByFlowId(String flowId, String tenantId);

    /**
     * 查询流程数据 包括已经被删除的
     * 慎用
     *
     * @param flowId
     * @return
     */
    Process getByFlowIdContainDeleted(String flowId);

    Process getByUniqueId(String uniqueId);

    void updateByFlowId(Process process);

    void stop(String flowId);

    /**
     * 创建流程
     *
     * @param processVO
     * @return
     */
    R<Object> create(ProcessVO processVO);


    /**
     * 编辑表单
     *
     * @param flowId 摸板ID
     * @param type   类型 stop using delete
     * @return 操作结果
     */
    R<Object> update(String flowId, String type, String groupId);


    /**
     * 查询所有关联的流程id
     *
     * @param flowIdList
     * @return
     */
    R<List<String>> getAllRelatedFlowId(List<String> flowIdList);

    /**
     * 根据主流程id集合 获取flowIdList
     *
     * @param uniqueIdList
     * @return
     */
    R<List<String>> getAllRelatedFlowIdByUniqueIdList(List<String> uniqueIdList);

}
