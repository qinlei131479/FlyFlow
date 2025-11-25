package cc.flyflow.upms.service.impl;


import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.DictTypeQueryVO;
import cc.flyflow.upms.entity.Dict;
import cc.flyflow.upms.entity.DictType;
import cc.flyflow.upms.mapper.DictTypeMapper;
import cc.flyflow.upms.service.ILocalDictService;
import cc.flyflow.upms.service.ILocalDictTypeService;
import cc.flyflow.upms.service.ITenantClearService;
import cc.flyflow.upms.service.SyncTenantApi;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static cc.flyflow.upms.entity.table.DictTypeTableDef.DICT_TYPE;


@Service
@RequiredArgsConstructor
public class LocalDictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements ILocalDictTypeService
        , ITenantClearService<DictType>, SyncTenantApi {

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
        QueryChain<DictType> queryChain = this.queryChain().eq(DictType::getDataType, queryParams.getDataType(), CharSequenceUtil.isNotBlank(queryParams.getDataType()));
        if (CharSequenceUtil.isNotBlank(keywords)) {
            queryChain.and(DICT_TYPE.NAME.like(keywords).or(DICT_TYPE.CODE.like(keywords)));
        }

        List<DictType> list = queryChain.list();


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
    public R<Object> updateDictType(DictType dictTypeForm) {


        String name = dictTypeForm.getName();
        String code = dictTypeForm.getCode();

        if (CharSequenceUtil.equals(code, FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY)) {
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
    public R<Object> saveDictType(DictType dictTypeForm) {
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
        this.save(dictTypeForm);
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
    public R<Object> deleteDictTypes(List<String> codeList) {
        if (CollUtil.isEmpty(codeList)) {
            return R.fail("删除数据为空");
        }

        if (CollUtil.contains(codeList, FlyFlowConstant.DICT_TYPE_SEAL_TYPE_KEY)) {
            return R.fail("印章类型不能删除");
        }


        // 删除字典数据项

        if (CollUtil.isNotEmpty(codeList)) {
            dictItemService.remove(QueryWrapper.create().in(Dict::getTypeCode, codeList));
        }
        // 删除字典类型
        this.remove(QueryWrapper.create().in(DictType::getCode, codeList));
        return R.success();
    }


    @Override
    public void syncTenantData(String tenantId) {
        TenantManager.withoutTenantCondition(() -> {
            List<DictType> dictTypeList = this.queryChain()
                    .eq(DictType::getTenantId, "default")
                    .list();
            for (DictType dictType : dictTypeList) {
                dictType.setId(null);
                dictType.setCreateTime(null);
                dictType.setUpdateTime(null);
                dictType.setTenantId(tenantId);
                this.save(dictType);
            }
        });
    }
}
