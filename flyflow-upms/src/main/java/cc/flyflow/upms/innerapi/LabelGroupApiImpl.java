package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.LabelGroupApi;
import cc.flyflow.outer.api.dto.third.LabelDto;
import cc.flyflow.outer.api.dto.third.LabelGroupDto;
import cc.flyflow.upms.entity.Label;
import cc.flyflow.upms.entity.LabelGroup;
import cc.flyflow.upms.service.ILocalLabelGroupService;
import cc.flyflow.upms.service.ILocalLabelService;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @className: LabelGroupApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:29
 * @Version: 1.0
 * @description:
 */
@Component
public class LabelGroupApiImpl implements LabelGroupApi {
    /**
     * 加载所有的标签组
     *
     * @return
     */
    @Override
    public List<LabelGroupDto> loadAllLabelGroup() {
        ILocalLabelGroupService labelGroupService = SpringUtil.getBean(ILocalLabelGroupService.class);
        ILocalLabelService labelService = SpringUtil.getBean(ILocalLabelService.class);

        List<LabelGroup> labelGroupList = labelGroupService.list();
        List<Label> labelList = labelService.list();


        List<LabelGroupDto> labelGroupDtoList = new ArrayList<>();
        for (LabelGroup labelGroup : labelGroupList) {

            List<Label> labels = labelList.stream().filter(w -> CharSequenceUtil.equals(w.getLabelGroupKey(), labelGroup.getKey())).toList();

            List<LabelDto> labelDtoList = new ArrayList<>();
            for (Label label : labels) {
                LabelDto labelDto = LabelDto.builder().id(String.valueOf(label.getKey())).name(label.getName()).build();
                labelDtoList.add(labelDto);
            }

            LabelGroupDto labelGroupDto = LabelGroupDto.builder().id(labelGroup.getKey())
                    .name(labelGroup.getName())
                    .status(labelGroup.getStatus())
                    .labelList(labelDtoList)
                    .build();
            labelGroupDtoList.add(labelGroupDto);

        }

        return labelGroupDtoList;
    }
}
