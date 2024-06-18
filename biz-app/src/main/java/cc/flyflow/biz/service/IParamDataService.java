package cc.flyflow.biz.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cc.flyflow.biz.entity.ParamData;
import cc.flyflow.common.dto.ParamDataDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;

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
     * @param paramDataDto
     * @return
     */
    R saveParamData(ParamDataDto paramDataDto);

    /***
     * 获取节点数据
     * @param paramGroupKey
     * @param paramKey
     * @return
     */
    R<String> getParamValue(String paramGroupKey, String paramKey);

    R<Node> getNode(String paramGroupKey, String paramKey);

}
