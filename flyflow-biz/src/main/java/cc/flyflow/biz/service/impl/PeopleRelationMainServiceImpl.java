package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.PeopleRelationMain;
import cc.flyflow.biz.mapper.PeopleRelationMainMapper;
import cc.flyflow.biz.service.IPeopleRelationMainService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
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
