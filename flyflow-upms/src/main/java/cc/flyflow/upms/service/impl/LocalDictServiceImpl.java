package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.Dict;
import cc.flyflow.upms.mapper.DictMapper;
import cc.flyflow.upms.service.ILocalDictService;
import cc.flyflow.upms.service.ITenantClearService;
import cc.flyflow.upms.service.SyncTenantApi;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class LocalDictServiceImpl extends ServiceImpl<DictMapper, Dict> implements ILocalDictService,
        ITenantClearService<Dict>, SyncTenantApi {

    /**
     * 字典数据项表单
     *
     * @param value    字典数据项ID
     * @param typeCode
     * @return
     */
    @Override
    public R<Dict> getDictForm(String value, String typeCode) {
        // 获取entity
        Dict entity = this.getOne(QueryWrapper.create()
                .eq(Dict::getValue, value)
                .eq(Dict::getTypeCode, typeCode)
        );

        if (entity == null) {
            return R.fail("字典数据项不存在");
        }
        return R.success(entity);
    }

    /**
     * 新增字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    @Override
    public R<Object> saveDict(Dict dictForm) {
        String name = dictForm.getName();
        String value = dictForm.getValue();

        if (CharSequenceUtil.equals(dictForm.getTypeCode(), FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY) && CharSequenceUtil.equals(value, FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY)) {
            //印章类型
            return R.fail("印章类型不能增加系统默认值：{}", value);

        }

        long count = this.count(QueryWrapper.create().eq(Dict::getValue, value).eq(Dict::getTypeCode, dictForm.getTypeCode()));

        if (count > 0) {
            return R.fail("值已存在");
        }
        count = this.count(QueryWrapper.create().eq(Dict::getName, name).eq(Dict::getTypeCode,
                dictForm.getTypeCode()));

        if (count > 0) {
            return R.fail("名称已存在");
        }
        // 持久化
        this.save(dictForm);
        return R.success();
    }

    /**
     * 批量保存数据
     *
     * @param dictList
     * @param typeCode
     * @return
     */
    @Transactional
    @Override
    public R<Object> batchSaveDict(List<Dict> dictList, String typeCode) {

        if (CharSequenceUtil.equals(typeCode, FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY)) {
            //印章类型
            for (Dict dict : dictList) {
                String value = dict.getValue();
                if (CharSequenceUtil.equals(value, FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY)) {
                    return R.fail("印章类型不能增加系统默认值：{}", value);
                }
            }

        }


        this.remove(QueryWrapper.create().eq(Dict::getTypeCode, typeCode));

        for (Dict dict : dictList) {
            dict.setTypeCode(typeCode);
        }

        this.saveBatch(dictList);

        return R.success();
    }

    /**
     * 修改字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    @Override
    public R<Object> updateDict(Dict dictForm) {
        String name = dictForm.getName();
        String value = dictForm.getValue();

        if (CharSequenceUtil.equals(dictForm.getTypeCode(), FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY) && CharSequenceUtil.equals(value, FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY)) {
            //印章类型
            return R.fail("印章类型不能是系统默认值：{}", value);
        }

        long count = this.count(QueryWrapper.create()
                .eq(Dict::getName, name)
                .ne(Dict::getValue, value)
                .eq(Dict::getTypeCode, dictForm.getTypeCode()));

        if (count > 0) {
            return R.fail("名称已存在");
        }

        Dict one = this.getOne(QueryWrapper.create().eq(Dict::getValue, value).eq(Dict::getTypeCode, dictForm.getTypeCode()));


        if (one == null) {
            return R.fail("字典不存在");
        }
        dictForm.setId(one.getId());
        this.updateById(dictForm);
        return R.success();
    }

    /**
     * 删除字典数据项
     *
     * @param valueList 字典数据项ID，多个以英文逗号(,)分割
     * @param typeCode
     * @return
     */
    @Override
    public R<Object> deleteDict(List<String> valueList, String typeCode) {
        if (CollUtil.isEmpty(valueList)) {
            return R.fail("删除数据为空");
        }


        // 删除字典数据项
        this.remove(QueryWrapper.create().eq(Dict::getTypeCode, typeCode).in(Dict::getValue, valueList));
        return R.success();
    }

    /**
     * 获取字典下拉列表
     *
     * @param typeCode
     * @param keywords
     * @return
     */
    @Override
    public R<List<Dict>> listDictOptions(String typeCode, String keywords) {
        // 数据字典项

        List<Dict> dictList = this.list(QueryWrapper.create().like(Dict::getName, keywords, CharSequenceUtil.isNotBlank(keywords))
                .eq(Dict::getTypeCode, typeCode).orderBy(Dict::getSort, true));


        return R.success(dictList);
    }

    @Override
    public void syncTenantData(String tenantId) {
        TenantManager.withoutTenantCondition(()->{
            List<Dict> dictList = this.queryChain()
                    .eq(Dict::getTenantId, "default")
                    .list();
            for (Dict dict : dictList) {
                dict.setId(null);
                dict.setCreateTime(null);
                dict.setUpdateTime(null);
                dict.setTenantId(tenantId);
                this.save(dict);
            }
        });
    }
}
