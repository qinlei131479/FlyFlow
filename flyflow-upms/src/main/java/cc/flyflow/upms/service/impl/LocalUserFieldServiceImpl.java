package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.UserFieldParamVO;
import cc.flyflow.upms.entity.UserField;
import cc.flyflow.upms.entity.UserFieldData;
import cc.flyflow.upms.mapper.UserFieldMapper;
import cc.flyflow.upms.service.ILocalUserFieldDataService;
import cc.flyflow.upms.service.ILocalUserFieldService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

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
public class LocalUserFieldServiceImpl extends ServiceImpl<UserFieldMapper, UserField> implements ILocalUserFieldService, ITenantClearService<UserField> {

    @Resource
    private ILocalUserFieldDataService userFieldDataService;

    /**
     * 保存变量
     *
     * @param userFieldParamVOList
     * @return
     */
    @Override
    public R<Object> save(List<UserFieldParamVO> userFieldParamVOList) {


            //先查询所有的
            List<UserField> userFieldListDb = this.list();
            //判断是否删除了
            for (UserField userField : userFieldListDb) {
                boolean b = userFieldParamVOList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getKey(), userField.getKey()));
                if (!b) {
                    Long count = userFieldDataService.count(QueryWrapper.create().eq(UserFieldData::getKey, userField.getKey()));
                    if (count > 0) {
                        return R.fail(CharSequenceUtil.format("字段[{}]已被使用，不能删除", userField.getName()));
                    }
                }
            }

        this.remove(QueryWrapper.create());
        for (UserFieldParamVO userFieldParamVO : userFieldParamVOList) {
            UserField userField = BeanUtil.copyProperties(userFieldParamVO, UserField.class);
            if (CharSequenceUtil.isBlank(userField.getKey())) {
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
    public R<List<UserField>> queryAll() {
        List<UserField> list = this.list();
        return R.success(list);
    }
}
