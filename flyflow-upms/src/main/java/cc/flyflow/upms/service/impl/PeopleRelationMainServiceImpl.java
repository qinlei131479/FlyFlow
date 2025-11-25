package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationMain;
import cc.flyflow.upms.mapper.PeopleRelationMainMapper;
import cc.flyflow.upms.service.IPeopleRelationMainService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/28 9:55
 */
@Service
@Slf4j
public class PeopleRelationMainServiceImpl extends ServiceImpl<PeopleRelationMainMapper, PeopleRelationMain> implements IPeopleRelationMainService, ITenantClearService<PeopleRelationMain> {
    /**
     * 查询列表
     *
     * @param bizCode
     * @return
     */
    @Override
    public R<List<PeopleRelationMain>> queryList(String bizCode) {
        List<PeopleRelationMain> list = this.list(QueryWrapper.create().eq(PeopleRelationMain::getBizCode, bizCode));
        return R.success(list);
    }

}
