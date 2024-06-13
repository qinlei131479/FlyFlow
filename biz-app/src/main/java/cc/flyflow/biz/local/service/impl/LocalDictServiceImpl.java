package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dict;
import cc.flyflow.biz.local.mapper.DictMapper;
import cc.flyflow.biz.local.service.ILocalDictService;
import cc.flyflow.biz.vo.DictQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LocalDictServiceImpl extends ServiceImpl<DictMapper, Dict> implements ILocalDictService {


    /**
     * 字典数据项分页列表
     *
     * @param queryParams
     * @return
     */
    @Override
    public R<PageResultDto<Dict>> getDictPage(DictQueryVO queryParams) {
        // 查询参数
        int pageNum = queryParams.getPageNum();
        int pageSize = queryParams.getPageSize();
        String keywords = queryParams.getKeywords();
        String typeCode = queryParams.getTypeCode();

        Page<Dict> page = this.lambdaQuery()
                .like(StrUtil.isNotBlank(keywords), Dict::getName, keywords)
                .eq(StrUtil.isNotBlank(typeCode), Dict::getTypeCode, typeCode)
                .select(Dict::getId, Dict::getName, Dict::getValue, Dict::getStatus)
                .page(new Page<>(pageNum, pageSize));

        PageResultDto<Dict> pageResultDto=new PageResultDto<>(page.getTotal(),page.getRecords());
        return R.success(pageResultDto);

    }

    /**
     * 字典数据项表单
     *
     * @param id 字典数据项ID
     * @return
     */
    @Override
    public R<Dict> getDictForm(Long id) {
        // 获取entity
        Dict entity = this.getOne(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getId, id)
                .select(
                        Dict::getId,
                        Dict::getTypeCode,
                        Dict::getName,
                        Dict::getValue,
                        Dict::getStatus,
                        Dict::getSort,
                        Dict::getRemark
                ));
        Assert.isTrue(entity != null, "字典数据项不存在");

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
     * 修改字典数据项
     *
     * @param dictForm 字典数据项表单
     * @return
     */
    @Override
    public R updateDict(Dict dictForm) {

        String name = dictForm.getName();
        String value = dictForm.getValue();
        Long count = this.lambdaQuery()
                .eq(Dict::getValue, value)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .ne(Dict::getId, dictForm.getId())
                .count();
        if (count > 0) {
            return R.fail("值已存在");
        }
        count = this.lambdaQuery().eq(Dict::getName, name)
                .eq(Dict::getTypeCode, dictForm.getTypeCode())
                .ne(Dict::getId, dictForm.getId())
                .count();
        if (count > 0) {
            return R.fail("名称已存在");
        }

        this.updateById(dictForm);
        return R.success();
    }

    /**
     * 删除字典数据项
     *
     * @param idsStr 字典数据项ID，多个以英文逗号(,)分割
     * @return
     */
    @Override
    public R deleteDict(List<String> idsStr) {
        Assert.isTrue(CollUtil.isNotEmpty(idsStr), "删除数据为空");


        // 删除字典数据项
        boolean result = this.removeByIds(idsStr);
        return R.success();
    }

    /**
     * 获取字典下拉列表
     *
     * @param typeCode
     * @return
     */
    @Override
    public R<List<Dict>> listDictOptions(String typeCode) {
        // 数据字典项
        List<Dict> dictList = this.list(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getTypeCode, typeCode)
        );
        return R.success(dictList);
    }
}
