package cc.flyflow.upms.service.impl;


import cc.flyflow.upms.entity.UserFieldData;
import cc.flyflow.upms.mapper.UserFieldDataMapper;
import cc.flyflow.upms.service.ILocalUserFieldDataService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户字段-数据 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-17
 */
@Service
public class LocalUserFieldDataServiceImpl extends ServiceImpl<UserFieldDataMapper, UserFieldData>
        implements ILocalUserFieldDataService, ITenantClearService<UserFieldData> {

}
