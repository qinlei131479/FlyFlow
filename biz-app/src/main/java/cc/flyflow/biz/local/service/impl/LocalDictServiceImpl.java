package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.local.mapper.DictMapper;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class LocalDictServiceImpl extends ServiceImpl<DictMapper, Dict> implements ILocalDictService ,
        ITenantClearService {

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 字典数据项表单
     *
     * @param value 字典数据项ID
     * @return
     */
    @Override
    public R<Dict> getDictForm(String value) {
        // 获取entity
        Dict entity = this.getOne(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getValue, value)
                .select(
                        Dict::getId,
                        Dict::getTypeCode,
                        Dict::getName,
                        Dict::getValue,
                        Dict::getStatus,
                        Dict::getSort,
                        Dict::getRemark
                ));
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
    public R saveDict(Dict dictForm) {
        String name = dictForm.getName();
        String value = dictForm.getValue();
        Long count = this.lambdaQuery()
                .eq(Dict::getValue, value)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .count();
        if (count > 0) {
            return R.fail("值已存在");
        }
        count = this.lambdaQuery().eq(Dict::getName, name)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .count();
        if (count > 0) {
            return R.fail("名称已存在");
        }
        // 持久化
        boolean result = this.save(dictForm);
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
    public R batchSaveDict(List<Dict> dictList, String typeCode) {
        this.lambdaUpdate().eq(Dict::getTypeCode,typeCode).remove();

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
    public R updateDict(Dict dictForm) {
        String name = dictForm.getName();
        String value = dictForm.getValue();


        long count = this.lambdaQuery().eq(Dict::getName, name)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .ne(Dict::getValue, value)
                .count();
        if (count > 0) {
            return R.fail("名称已存在");
        }

        Dict one = this.lambdaQuery()
                .eq(Dict::getValue, value)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .one();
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
     * @return
     */
    @Override
    public R deleteDict(List<String> valueList) {
        Assert.isTrue(CollUtil.isNotEmpty(valueList), "删除数据为空");


        // 删除字典数据项
       this.lambdaUpdate().in(Dict::getValue,valueList).remove();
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


        List<Dict> dictList = this.list(new LambdaQueryWrapper<Dict>()
                .like(StrUtil.isNotBlank(keywords), Dict::getName, keywords)
                .eq(Dict::getTypeCode, typeCode)
                .orderByAsc(Dict::getSort)
        );
        return R.success(dictList);
    }
}
