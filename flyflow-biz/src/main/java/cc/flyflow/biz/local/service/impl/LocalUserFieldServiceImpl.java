package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.UserField;
import cc.flyflow.biz.entity.UserFieldData;
import cc.flyflow.biz.local.mapper.UserFieldMapper;
import cc.flyflow.biz.local.service.ILocalUserFieldDataService;
import cc.flyflow.biz.local.service.ILocalUserFieldService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.UserFieldParamVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserFieldDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 用户字段 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-17
 */
@Service
public class LocalUserFieldServiceImpl extends ServiceImpl<UserFieldMapper, UserField> implements ILocalUserFieldService , ITenantClearService {

    @Resource
    private ILocalUserFieldDataService userFieldDataService;
    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 保存变量
     *
     * @param userFieldParamVOList
     * @return
     */
    @Override
    public R save(List<UserFieldParamVO> userFieldParamVOList) {

        {
            //先查询所有的
            List<UserField> userFieldListDb = this.lambdaQuery().list();
            //判断是否删除了
            for (UserField userField : userFieldListDb) {
                boolean b = userFieldParamVOList.stream().anyMatch(w -> StrUtil.equals(w.getKey(), userField.getKey()));
                if(!b){
                    Long count = userFieldDataService.lambdaQuery().eq(UserFieldData::getKey, userField.getKey()).count();
                    if(count>0){
                        return R.fail(StrUtil.format("字段[{}]已被使用，不能删除",userField.getName()));
                    }
                }
            }
        }
        this.remove(new LambdaQueryWrapper<>());
        for (UserFieldParamVO userFieldParamVO : userFieldParamVOList) {
            UserField userField = BeanUtil.copyProperties(userFieldParamVO, UserField.class);
            if(StrUtil.isBlank(userField.getKey())){
                userField.setKey(IdUtil.fastSimpleUUID());
            }
            this.save(userField);
        }
        return R.success();
    }

    /**
     * 查询用户属性字段
     *
     * @return
     */
    @Override
    public R queryAll() {
        List<UserFieldDto> userFieldList = ApiStrategyFactory.getStrategy().queryUserFieldList();

        return R.success(userFieldList);
    }
}
