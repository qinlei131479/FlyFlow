package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.PeopleRelationBiz;
import cc.flyflow.biz.mapper.PeopleRelationBizMapper;
import cc.flyflow.biz.service.IPeopleRelationBizService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 9:55
 */
@Service
@Slf4j
public class PeopleRelationBizServiceImpl extends ServiceImpl<PeopleRelationBizMapper, PeopleRelationBiz> implements IPeopleRelationBizService, ITenantClearService
{
    /**
     * 列表
     *
     * @return
     */
    @Override
    public R<List<PeopleRelationBiz>> queryList() {
        return R.success(this.list());
    }

    /**
     * 新增
     *
     * @param peopleRelationBiz
     * @return
     */
    @Override
    public R add(PeopleRelationBiz peopleRelationBiz) {
        // 实体对象转换 form->entity

        String name = peopleRelationBiz.getName();
        String code = peopleRelationBiz.getCode();
        Long count = this.lambdaQuery().eq(PeopleRelationBiz::getCode, code).count();
        if (count > 0) {
            return R.fail("编码已存在");
        }
        count = this.lambdaQuery().eq(PeopleRelationBiz::getName, name).count();
        if (count > 0) {
            return R.fail("名称已存在");
        }

        // 持久化
        boolean result = this.save(peopleRelationBiz);
        return R.success();
    }

    /**
     * 修改
     *
     * @param peopleRelationBiz
     * @return
     */
    @Override
    public R edit(PeopleRelationBiz peopleRelationBiz) {

        String name = peopleRelationBiz.getName();
        String code = peopleRelationBiz.getCode();

        long count = this.lambdaQuery()
                .eq(PeopleRelationBiz::getName, name)
                .ne(PeopleRelationBiz::getCode, code)
                .count();
        if (count > 0) {
            return R.fail("名称已存在");
        }


        // 获取字典类型
        PeopleRelationBiz one = this.lambdaQuery().eq(PeopleRelationBiz::getCode, code).one();
        if (one == null) {
            return R.fail("字典类型不存在");
        }
        peopleRelationBiz.setId(one.getId());
        this.updateById(peopleRelationBiz);

        return R.success();
    }

    /**
     * 获取单条业务数据
     *
     * @param code 编码
     * @return
     */
    @Override
    public R<PeopleRelationBiz> getOne(String code) {
        // 获取entity
        PeopleRelationBiz entity = this.getOne(new LambdaQueryWrapper<PeopleRelationBiz>()
                .eq(PeopleRelationBiz::getCode, code)
                );
        if (entity == null) {
            return R.fail("数据不存在");
        }

        // 实体转换

        return R.success(entity);
    }

    /**
     * 删除
     *
     * @param idsStr
     * @return
     */
    @Transactional
    @Override
    public R delList(List<String> idsStr) {

        Assert.isTrue(CollUtil.isNotEmpty(idsStr), "删除数据为空");


        List<PeopleRelationBiz> list = this.lambdaQuery().in(PeopleRelationBiz::getId, idsStr).list();
        List<String> codeList = list.stream().map(PeopleRelationBiz::getCode).collect(Collectors.toList());
        this.removeByIds(idsStr);

        return R.success();
    }

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
}
