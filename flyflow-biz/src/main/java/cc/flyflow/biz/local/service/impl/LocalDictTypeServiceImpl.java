package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.entity.DictType;
import cc.flyflow.biz.local.mapper.DictTypeMapper;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.local.service.ILocalDictTypeService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class LocalDictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements ILocalDictTypeService
        , ITenantClearService<DictType> {

    private final ILocalDictService dictItemService;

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

        QueryWrapper queryWrapper = QueryWrapper.create()
                .eq(DictType::getDataType, queryParams.getDataType(), StrUtil.isNotBlank(queryParams.getDataType()))
                .and(w->{
                    w.like(DictType::getName, keywords).or(q->{
                       q.like(DictType::getCode,keywords);
                    });
                },StrUtil.isNotBlank(keywords));
        List<DictType> list = this.list(queryWrapper);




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

        DictType entity = this.getOne(QueryWrapper.create().eq(DictType::getCode, code));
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

        if(StrUtil.equals(code, FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY)){
            return R.fail("印章类型不能修改");
        }

        long count = this.count(QueryWrapper.create().eq(DictType::getName, name)
                .ne(DictType::getCode, code));

        if (count > 0) {
            return R.fail("名称已存在");
        }


        // 获取字典类型
        DictType sysDictType = this.getOne(QueryWrapper.create().eq(DictType::getCode, code));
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

        long count = this.count(QueryWrapper.create().eq(DictType::getCode, code));
        if (count > 0) {
            return R.fail("编码已存在");
        }
        count = this.count(QueryWrapper.create().eq(DictType::getName, name));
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
     * @param codeList 字典类型ID，多个以英文逗号(,)分割
     * @return
     */
    @Override
    @Transactional
    public R deleteDictTypes(List<String> codeList) {

        Assert.notEmpty(codeList, "删除数据为空");

        if(CollUtil.contains(codeList, FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY)){
            return R.fail("印章类型不能删除");
        }


        // 删除字典数据项

        if (CollectionUtil.isNotEmpty(codeList)) {
            dictItemService.remove(QueryWrapper.create() .in(Dict::getTypeCode, codeList));
        }
        // 删除字典类型
        this.remove(QueryWrapper.create().in(DictType::getCode,codeList));
        return R.success();
    }


}
