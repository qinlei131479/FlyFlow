package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ParamData;
import cc.flyflow.biz.mapper.ParamDataMapper;
import cc.flyflow.biz.service.IParamDataService;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程节点数据 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
@Slf4j
@Service
public class ParamDataServiceImpl extends ServiceImpl<ParamDataMapper, ParamData> implements IParamDataService {


    /**
     * 保存流程节点数据
     *
     * @param paramDataDto
     * @return
     */
    @Override
    public R saveParamData(ParamDataDto paramDataDto) {


        ParamData paramData = BeanUtil.copyProperties(paramDataDto, ParamData.class);
        paramData.setTenantId(TenantUtil.get());
        this.save(paramData);


        return R.success();
    }

    /**
     * 保存或者更新数据 并清理缓存
     *
     * @param paramDataDto
     * @return
     */
    @Override
    public R saveOrUpdateParamData(ParamDataDto paramDataDto) {

        String paramGroupKey = paramDataDto.getParamGroupKey();
        String paramKey = paramDataDto.getParamKey();

        ParamData dbData = this.getOne(QueryWrapper.create().eq(ParamData::getParamGroupKey, paramGroupKey)
                .eq(ParamData::getParamKey, paramKey));
        if (dbData != null) {
            //存在了
            //那就更新
            dbData.setData(paramDataDto.getData());
            this.updateById(dbData);
            return R.success();

        }
        ParamData paramData = BeanUtil.copyProperties(paramDataDto, ParamData.class);
        paramData.setTenantId(TenantUtil.get());
        this.save(paramData);


        return R.success();
    }

    /***
     * 获取节点数据
     * 如果没有数据 不缓存
     * @param paramGroupKey
     * @param paramKey
     * @param tenantId
     * @return
     */
    @Override
    public R<String> getParamValue(String paramGroupKey, String paramKey, String tenantId) {
        //发起人用户任务
        if (StrUtil.startWith(paramKey, FlyFlowConstant.VariableKey.START_NODE)) {
            paramKey = FlyFlowConstant.VariableKey.START_NODE;
        }

        final String paramKeyFinal = paramKey;

        ParamData paramData = TenantManager.withoutTenantCondition(() -> {
            return this.getOne(QueryWrapper.create().eq(ParamData::getParamGroupKey, paramGroupKey)
                    .eq(ParamData::getParamKey, paramKeyFinal)
                    .eq(ParamData::getTenantId, tenantId, StrUtil.isNotBlank(tenantId))
            );
        });


        if (paramData == null) {
            return R.fail("数据不存在");
        }

        return R.success(paramData.getData());
    }

    /**
     * 返回节点数据
     *
     * @param paramGroupKey
     * @param paramKey
     * @return
     */
    @Override
    public R<Node> getNode(String paramGroupKey, String paramKey) {
        String data = getParamValue(paramGroupKey, paramKey, TenantUtil.get()).getData();
        return R.success(JsonUtil.parseObject(data, Node.class));
    }

    @Override
    public R<Node> getNode(String paramGroupKey, String paramKey, String tenantId) {
        String data = getParamValue(paramGroupKey, paramKey, tenantId).getData();
        return R.success(JsonUtil.parseObject(data, Node.class));
    }

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @param tenantId
     * @return
     */
    @Override
    public R<List<ParamDataDto>> queryByGroupKey(String paramGroupKey, String tenantId) {

        List<ParamData> paramDataList =  TenantManager.withoutTenantCondition(() -> {
            return this.
                    list(QueryWrapper.create()
                            .eq(ParamData::getTenantId, tenantId)
                            .eq(ParamData::getParamGroupKey, paramGroupKey)
                            .orderBy(ParamData::getCreateTime, false));
        });
        List<ParamDataDto> paramDataDtos = BeanUtil.copyToList(paramDataList, ParamDataDto.class);
        return R.success(paramDataDtos);
    }
}
