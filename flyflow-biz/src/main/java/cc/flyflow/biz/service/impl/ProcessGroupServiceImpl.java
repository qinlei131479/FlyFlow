package cc.flyflow.biz.service.impl;

import cc.flyflow.common.dto.R;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cc.flyflow.biz.entity.ProcessGroup;
import cc.flyflow.biz.mapper.ProcessGroupMapper;
import cc.flyflow.biz.service.IProcessGroupService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import cc.flyflow.common.utils.TenantUtil;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-25
 */
@Service
public class ProcessGroupServiceImpl extends ServiceImpl<ProcessGroupMapper, ProcessGroup> implements IProcessGroupService {

    @PostConstruct
    public void init() {
//        int index=0;
//        List<ProcessGroup> processGroupList = this.lambdaQuery()
//                .eq(ProcessGroup::getTenantId,TenantUtil.get())
//                .orderByAsc(ProcessGroup::getSort).list();
//        for (ProcessGroup processGroup : processGroupList) {
//
//            this.lambdaUpdate().set(ProcessGroup::getSort,index)
//                    .eq(ProcessGroup::getId,processGroup.getId())
//                    .update();
//
//            index++;
//        }
    }

    /**
     * 组列表
     *
     * @return
     */
    @Override
    public R<List<ProcessGroup>> queryList() {
        List<ProcessGroup> processGroupList = this
                .list(QueryWrapper.create().eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, false));

        return R.success(processGroupList);
    }

    /**
     * 新增表单分组
     *
     * @param processGroup 分组名
     * @return 添加结果
     */
    @Override
    public R create(ProcessGroup processGroup) {
        List<ProcessGroup> list = this.list(QueryWrapper.create().orderBy(ProcessGroup::getSort, false));
        ProcessGroup pg = new ProcessGroup();
        pg.setSort(list.isEmpty() ? 0 : list.get(0).getSort() + 1);
        pg.setGroupName(processGroup.getGroupName());
        pg.setTenantId(TenantUtil.get());

        this.save(pg);
        return R.success();
    }

    /**
     * 上移
     *
     * @param processGroup
     * @return
     */
    @Override
    public R topSort(ProcessGroup processGroup) {
        ProcessGroup pg = this.getById(processGroup.getId());
        Integer sort = pg.getSort();

        List<ProcessGroup> list = this
                .list(QueryWrapper.create().gt(ProcessGroup::getSort, sort)
                        .eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, true));
        ProcessGroup pg1 = list.get(0);
        Integer sort1 = pg1.getSort();

        pg.setSort(sort1);
        this.updateById(pg);

        pg1.setSort(sort);
        this.updateById(pg1);


        return R.success();
    }

    /**
     * 下移
     *
     * @param processGroup
     * @return
     */
    @Override
    public R bottomSort(ProcessGroup processGroup) {
        ProcessGroup pg = this.getById(processGroup.getId());
        Integer sort = pg.getSort();

        List<ProcessGroup> list = this
                .list(QueryWrapper.create().lt(ProcessGroup::getSort, sort)
                        .eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, false));
        if(CollUtil.isEmpty(list)){
            return R.fail("已经是最下方了，不能移动了");
        }
        ProcessGroup pg1 = list.get(0);
        Integer sort1 = pg1.getSort();

        pg.setSort(sort1);
        this.updateById(pg);

        pg1.setSort(sort);
        this.updateById(pg1);
        return R.success();
    }

    /**
     * 修改组
     *
     * @param processGroup
     * @return
     */
    @Override
    public R edit(ProcessGroup processGroup) {
        ProcessGroup pg = this.getById(processGroup.getId());

        pg.setGroupName(processGroup.getGroupName());

        BeanUtil.copyProperties(processGroup, pg, CopyOptions.create().setIgnoreNullValue(true));

        this.updateById(pg);
        return R.success();
    }

    /**
     * 删除分组
     *
     * @param id
     * @return
     */
    @Override
    public R delete(String id) {
        this.removeById(id);
        return R.success();
    }
}
