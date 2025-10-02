package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ParamData;
import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.node.Node;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 流程节点数据 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
public interface IParamDataService extends IService<ParamData> {

    /**
     * 保存流程节点数据
     *
     * @param paramDataDto
     * @return
     */
    R<Object> saveParamData(ParamDataDto paramDataDto);

    /**
     * 保存或者更新数据 并清理缓存
     *
     * @param paramDataDto
     * @return
     */
    R<Object> saveOrUpdateParamData(ParamDataDto paramDataDto);

    /***
     * 获取节点数据
     * @param paramGroupKey
     * @param paramKey
     * @param tenantId
     * @return
     */
    R<String> getParamValue(String paramGroupKey, String paramKey, String tenantId);


    R<Node> getNode(String paramGroupKey, String paramKey);

    R<Node> getNode(String paramGroupKey, String paramKey, String tenantId);

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @param tenantId
     * @return
     */
    R<List<ParamDataDto>> queryByGroupKey(String paramGroupKey, String tenantId);
}
