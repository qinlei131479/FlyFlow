package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.DictTypeDto;

import java.util.List;

/**
 * @className: DictTypeApi
 * @author: xiaoge
 * @date: 2025/9/28 16:46
 * @Version: 1.0
 * @description:
 */
public interface DictTypeApi {
    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    List<DictTypeDto> queryDictTypeList(String keywords, String dataType);

}
