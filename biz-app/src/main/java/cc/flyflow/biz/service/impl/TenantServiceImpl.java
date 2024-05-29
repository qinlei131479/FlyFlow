package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.mapper.TenantMapper;
import cc.flyflow.biz.service.ITenantService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements ITenantService {

}
