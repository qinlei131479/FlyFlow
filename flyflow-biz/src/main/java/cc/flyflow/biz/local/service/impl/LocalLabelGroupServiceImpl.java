package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Label;
import cc.flyflow.biz.entity.LabelGroup;
import cc.flyflow.biz.entity.UserLabel;
import cc.flyflow.biz.local.mapper.LabelGroupMapper;
import cc.flyflow.biz.local.service.ILocalLabelGroupService;
import cc.flyflow.biz.local.service.ILocalLabelService;
import cc.flyflow.biz.local.service.ILocalUserLabelService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.LabelDto;
import cc.flyflow.common.dto.third.LabelGroupDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalLabelGroupServiceImpl extends ServiceImpl<LabelGroupMapper, LabelGroup> implements ILocalLabelGroupService, ITenantClearService<LabelGroup> {
    @Resource
    private ILocalUserLabelService userLabelService;
    @Resource
    private ILocalLabelService labelService;






    /**
     * 创建标签组
     *
     * @param labelGroupDto
     * @return
     */
    @Transactional
    @Override
    public R create(LabelGroupDto labelGroupDto) {
        String key = labelGroupDto.getId();
        Long count = this.count(QueryWrapper.create().eq(LabelGroup::getKey, key));
        if (count > 0) {
            return R.fail("标签组编码已存在");
        }
        String name = labelGroupDto.getName();
        count = this.count(QueryWrapper.create().eq(LabelGroup::getName, name));
        if (count > 0) {
            return R.fail("标签组名字已存在");
        }
        //处理标签
        List<LabelDto> labelList = labelGroupDto.getLabelList();

        if(CollUtil.isNotEmpty(labelList)) {
            Set<String> collect = labelList.stream().map(LabelDto::getName).collect(Collectors.toSet());

            if (collect.size() != labelList.size()) {
                return R.fail("标签名字不能重复");
            }

        }
            LabelGroup labelGroup = new LabelGroup();
        labelGroup.setName(name);
        labelGroup.setKey(key);
        labelGroup.setStatus(labelGroupDto.getStatus());
        this.save(labelGroup);

        //处理标签

        if(CollUtil.isNotEmpty(labelList)){


            for (LabelDto labelDto : labelList) {
                Label label=new Label();
                label.setName(labelDto.getName());
                label.setKey(IdUtil.fastSimpleUUID());
                label.setLabelGroupKey(key);
                labelService.save(label);
            }
        }

        return R.success();
    }

    /**
     * 修改标签组
     *
     * @param labelGroupDto
     * @return
     */
    @Override
    public R edit(LabelGroupDto labelGroupDto) {
        String tenantId = TenantUtil.get();
        String key = labelGroupDto.getId();
        Long count = this
                .count(QueryWrapper.create().eq(LabelGroup::getKey, key));
        if (count == 0) {
            return R.fail("标签组不存在");
        }
        String name = labelGroupDto.getName();
        count = this
                .count(QueryWrapper.create().ne(LabelGroup::getKey, key)
                        .eq(LabelGroup::getName, name));
        if (count > 0) {
            return R.fail("标签组名字已存在");
        }
        //处理标签
        List<LabelDto> labelList = labelGroupDto.getLabelList();

        if(CollUtil.isNotEmpty(labelList)) {

            Set<String> collect = labelList.stream().map(LabelDto::getName).collect(Collectors.toSet());

            if (collect.size() != labelList.size()) {
                return R.fail("标签名字不能重复");
            }
        }
this.updateChain()  .set(LabelGroup::getName, labelGroupDto.getName())
        .set(LabelGroup::getStatus, labelGroupDto.getStatus())
        .eq(LabelGroup::getKey, key).update();




        //处理标签

        if(CollUtil.isNotEmpty(labelList)){

            Set<String> collect = labelList.stream().map(LabelDto::getName).collect(Collectors.toSet());


            //要删除的标签
            List<Label> delList = labelService.list(QueryWrapper.create().eq(Label::getLabelGroupKey, key).notIn(Label::getName, collect));
            for (Label label : delList) {
                userLabelService

                        .remove(QueryWrapper.create()              .eq(UserLabel::getLabelKey,label.getKey())
                                .eq(UserLabel::getLabelGroupKey,label.getLabelGroupKey()));
            }
            labelService.remove(QueryWrapper.create().eq(Label::getLabelGroupKey,key).notIn(Label::getName, collect));

            List<Label> list = labelService.list(QueryWrapper.create().eq(Label::getLabelGroupKey, key));
            if(list.size()<labelList.size()){
                for (LabelDto labelDto : labelList) {
                    boolean b = list.stream().anyMatch(w -> StrUtil.equals(w.getName(), labelDto.getName()));
                    if(b){
                        continue;
                    }
                    Label label=new Label();
                    label.setName(labelDto.getName());
                    label.setKey(IdUtil.fastSimpleUUID());
                    label.setLabelGroupKey(key);
                    labelService.save(label);
                }
            }
        }else{
            labelService.remove(QueryWrapper.create().eq(Label::getLabelGroupKey,key));

            userLabelService

                    .remove(QueryWrapper.create().eq(UserLabel::getLabelGroupKey,key));

        }
        return R.success();
    }

    /**
     * 删除岗位
     *
     * @param labelGroupDto
     * @return
     */
    @Transactional
    @Override
    public R delete(LabelGroupDto labelGroupDto) {
        this.remove(QueryWrapper.create().eq(LabelGroup::getKey, labelGroupDto.getId()));

        userLabelService.remove(QueryWrapper.create().eq(UserLabel::getLabelGroupKey, labelGroupDto.getId()));

        labelService.remove(QueryWrapper.create().eq(Label::getLabelGroupKey,labelGroupDto.getId()));

        return R.success();
    }


}
