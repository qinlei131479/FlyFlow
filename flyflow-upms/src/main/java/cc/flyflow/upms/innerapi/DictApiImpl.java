package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.DictApi;
import cc.flyflow.outer.api.dto.third.DictDto;
import cc.flyflow.upms.entity.Dict;
import cc.flyflow.upms.service.ILocalDictService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @className: DictApi
 * @author: xiaoge
 * @date: 2025/9/28 16:47
 * @Version: 1.0
 * @description:
 */
@Component
public class DictApiImpl implements DictApi {
    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    @Override
    public List<DictDto> queryDictList(String keywords, String typeCode) {
        List<Dict> data = SpringUtil.getBean(ILocalDictService
                .class).listDictOptions(typeCode, keywords).getData();
        return BeanUtil.copyToList(data, DictDto.class);
    }
}
