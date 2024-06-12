package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.entity.DictType;
import cc.flyflow.biz.local.mapper.DictTypeMapper;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.local.service.ILocalDictTypeService;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class LocalDictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements ILocalDictTypeService {

    private final ILocalDictService dictItemService;

    /**
     * 字典分页列表
     *
     * @param queryParams 分页查询对象
     * @return
     */
    @Override
    public R<PageResultDto<DictType>> getDictTypePage(DictTypeQueryVO queryParams) {
        // 查询参数
        int pageNum = queryParams.getPageNum();
        int pageSize = queryParams.getPageSize();
        String keywords = queryParams.getKeywords();

        Page<DictType> page = this.lambdaQuery().like(StrUtil.isNotBlank(keywords), DictType::getName, keywords)
                .or()
                .like(StrUtil.isNotBlank(keywords), DictType::getCode, keywords)
                .select(
                        DictType::getId,
                        DictType::getName,
                        DictType::getCode,
                        DictType::getStatus,
                        DictType::getRemark
                ).page(new Page<>(pageNum, pageSize));

        PageResultDto<DictType> pageResultDto=new PageResultDto<>(page.getTotal(),page.getRecords());

        return R.success(pageResultDto);
    }

    /**
     * 获取字典类型表单详情
     *
     * @param id 字典类型ID
     * @return
     */
    @Override
    public R<DictType> getDictTypeForm(Long id) {
        // 获取entity
        DictType entity = this.getOne(new LambdaQueryWrapper<DictType>()
                .eq(DictType::getId, id)
                .select(
                        DictType::getId,
                        DictType::getName,
                        DictType::getCode,
                        DictType::getStatus,
                        DictType::getRemark
                ));
        Assert.isTrue(entity != null, "字典类型不存在");

        // 实体转换

        return R.success(entity);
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

        // 持久化
        boolean result = this.save(dictTypeForm);
        return R.success();
    }


    /**
     * 修改字典类型
     *
     * @param dictTypeForm 字典类型表单
     * @return
     */
    @Override
    public R updateDictType(DictType dictTypeForm) {
        Long id = dictTypeForm.getId();
        // 获取字典类型
        DictType sysDictType = this.getById(id);
        Assert.isTrue(sysDictType != null, "字典类型不存在");
        dictTypeForm.setId(id);
        boolean result = this.updateById(dictTypeForm);
        if (result) {
            // 字典类型code变化，同步修改字典项的类型code
            String oldCode = sysDictType.getCode();
            String newCode = dictTypeForm.getCode();
            if (!StrUtil.equals(oldCode, newCode)) {
                dictItemService.update(new LambdaUpdateWrapper<Dict>()
                        .eq(Dict::getTypeCode, oldCode)
                        .set(Dict::getTypeCode, newCode)
                );
            }
        }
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
    public R deleteDictTypes(String idsStr) {

        Assert.isTrue(StrUtil.isNotBlank(idsStr), "删除数据为空");

        List ids = Arrays.asList(idsStr.split(","))
                .stream()
                .collect(Collectors.toList());

        // 删除字典数据项
        List<String> dictTypeCodes = this.list(new LambdaQueryWrapper<DictType>()
                        .in(DictType::getId, ids)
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
        boolean result = this.removeByIds(ids);
        return R.success();
    }

    /**
     * 获取字典类型的数据项
     *
     * @param typeCode
     * @return
     */
    @Override
    public R<List<Dict>> listDictItemsByTypeCode(String typeCode) {
        // 数据字典项
        List<Dict> dictItems = dictItemService.list(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getTypeCode, typeCode)
                .select(Dict::getValue, Dict::getName)
        );

        return R.success(dictItems);
    }


}
