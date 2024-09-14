package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.PeopleRelationMain;
import cc.flyflow.biz.mapper.PeopleRelationMainMapper;
import cc.flyflow.biz.service.IPeopleRelationMainService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class PeopleRelationMainServiceImpl extends ServiceImpl<PeopleRelationMainMapper, PeopleRelationMain> implements IPeopleRelationMainService, ITenantClearService {
    /**
     * 查询列表
     *
     * @param bizCode
     * @return
     */
    @Override
    public R<List<PeopleRelationMain>> queryList(String bizCode) {
        List<PeopleRelationMain> list = this.lambdaQuery().eq(PeopleRelationMain::getBizCode, bizCode).list();
        return R.success(list);
    }

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
}
