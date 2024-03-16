package cc.flyflow.biz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cc.flyflow.biz.entity.UserCert;
import cc.flyflow.biz.mapper.UserCertMapper;
import cc.flyflow.biz.service.IUserCertService;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
@Service
public class UserCertServiceImpl extends ServiceImpl<UserCertMapper,UserCert> implements IUserCertService {
}
