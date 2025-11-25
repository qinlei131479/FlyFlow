package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.LabelGroupDto;

import java.util.List;

/**
 * @className: LabelGroupAPi
 * @author: xiaoge
 * @date: 2025/9/28 16:29
 * @Version: 1.0
 * @description:
 */
public interface LabelGroupApi {
    /**
     * 加载所有的标签组
     *
     * @return
     */
    List<LabelGroupDto> loadAllLabelGroup();

}
