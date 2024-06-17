package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.entity.DictType;
import cc.flyflow.biz.local.mapper.DictTypeMapper;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.local.service.ILocalDictTypeService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class LocalDictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements ILocalDictTypeService , ITenantClearService {

    private final ILocalDictService dictItemService;
    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 字典分页列表
     *
     * @param queryParams 分页查询对象
     * @return
     */
    @Override
    public R<List<DictType>> getDictTypePage(DictTypeQueryVO queryParams) {
        // 查询参数
        String keywords = queryParams.getKeywords();

        List<DictType> list = this.lambdaQuery().like(StrUtil.isNotBlank(keywords), DictType::getName, keywords)
                .or()
                .like(StrUtil.isNotBlank(keywords), DictType::getCode, keywords)
                .select(
                        DictType::getId,
                        DictType::getName,
                        DictType::getCode,
                        DictType::getStatus,
                        DictType::getRemark
                )
                .list();


        return R.success(list);
    }

    /**
     * 获取字典类型表单详情
     *
     * @param code 字典类型ID
     * @return
     */
    @Override
    public R<DictType> getDictTypeForm(String code) {
        // 获取entity
        DictType entity = this.getOne(new LambdaQueryWrapper<DictType>()
                .eq(DictType::getCode, code)
                .select(
                        DictType::getId,
                        DictType::getName,
                        DictType::getCode,
                        DictType::getStatus,
                        DictType::getRemark
                ));
        if (entity == null) {
            return R.fail("字典类型不存在");
        }

        // 实体转换

        return R.success(entity);
    }


    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @Transactional
    @Override
    public R updateDictType(DictType dictTypeForm) {


        String name = dictTypeForm.getName();
        String code = dictTypeForm.getCode();

        long count = this.lambdaQuery()
                .eq(DictType::getName, name)
                .ne(DictType::getCode, code)
                .count();
        if (count > 0) {
            return R.fail("名称已存在");
        }


        // 获取字典类型
        DictType sysDictType = this.lambdaQuery().eq(DictType::getCode, code).one();
        if (sysDictType == null) {
            return R.fail("字典类型不存在");
        }
        dictTypeForm.setId(sysDictType.getId());
        this.updateById(dictTypeForm);

        return R.success();
    }

    /**
     * 新增字典类型
     *
     * @param dictTypeForm
     * @return
     */
    @Override
    public R saveDictType(DictType dictTypeForm) {
        // 实体对象转换 form->entity

        String name = dictTypeForm.getName();
        String code = dictTypeForm.getCode();
        Long count = this.lambdaQuery().eq(DictType::getCode, code).count();
        if (count > 0) {
            return R.fail("编码已存在");
        }
        count = this.lambdaQuery().eq(DictType::getName, name).count();
        if (count > 0) {
            return R.fail("名称已存在");
        }

        // 持久化
        boolean result = this.save(dictTypeForm);
        return R.success();
    }


    /**
     * 删除字典类型
     *
     * @param idsStr 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    @Override
    @Transactional
    public R deleteDictTypes(List<String> idsStr) {

        Assert.isTrue(CollUtil.isNotEmpty(idsStr), "删除数据为空");


        // 删除字典数据项
        List<String> dictTypeCodes = this.list(new LambdaQueryWrapper<DictType>()
                        .in(DictType::getId, idsStr)
                        .select(DictType::getCode))
                .stream()
                .map(dictType -> dictType.getCode())
                .collect(Collectors.toList()
                );
        if (CollectionUtil.isNotEmpty(dictTypeCodes)) {
            dictItemService.remove(new LambdaQueryWrapper<Dict>()
                    .in(Dict::getTypeCode, dictTypeCodes));
        }
        // 删除字典类型
        boolean result = this.removeByIds(idsStr);
        return R.success();
    }


}
