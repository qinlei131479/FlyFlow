package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.DictTypeApi;
import cc.flyflow.outer.api.dto.third.DictTypeDto;
import cc.flyflow.upms.dto.request.DictTypeQueryVO;
import cc.flyflow.upms.entity.DictType;
import cc.flyflow.upms.service.ILocalDictTypeService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @className: DictTypeApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:46
 * @Version: 1.0
 * @description:
 */
@Component
public class DictTypeApiImpl implements DictTypeApi {
    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    @Override
    public List<DictTypeDto> queryDictTypeList(String keywords, String dataType) {
        DictTypeQueryVO queryParams = new DictTypeQueryVO();
        queryParams.setKeywords(keywords);
        queryParams.setDataType(dataType);


        List<DictType> data = SpringUtil.getBean(ILocalDictTypeService.class).getDictTypePage(queryParams).getData();
        return BeanUtil.copyToList(data, DictTypeDto.class);
    }
}
