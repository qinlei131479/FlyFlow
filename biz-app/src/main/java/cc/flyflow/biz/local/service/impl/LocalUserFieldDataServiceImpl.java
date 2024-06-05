package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.UserFieldData;
import cc.flyflow.biz.local.mapper.UserFieldDataMapper;
import cc.flyflow.biz.local.service.ILocalUserFieldDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class LocalUserFieldDataServiceImpl extends ServiceImpl<UserFieldDataMapper, UserFieldData> implements ILocalUserFieldDataService {

}
