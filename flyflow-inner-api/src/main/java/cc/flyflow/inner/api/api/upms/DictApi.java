package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.DictDto;

import java.util.List;

/**
 * @className: DictApi
 * @author: xiaoge
 * @date: 2025/9/28 16:46
 * @Version: 1.0
 * @description:
 */
public interface DictApi {

    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    List<DictDto> queryDictList(String keywords, String typeCode);

}
