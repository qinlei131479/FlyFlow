package com.cxygzl.biz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.entity.UserCert;
import com.cxygzl.biz.mapper.UserCertMapper;
import com.cxygzl.biz.service.IUserCertService;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
@Service
public class UserCertServiceImpl extends ServiceImpl<UserCertMapper,UserCert> implements IUserCertService {
}
