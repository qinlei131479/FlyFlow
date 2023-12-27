package com.cxygzl.biz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.entity.ProcessMain;
import com.cxygzl.biz.mapper.ProcessMainMapper;
import com.cxygzl.biz.service.IProcessMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProcessMainServiceImpl extends ServiceImpl<ProcessMainMapper, ProcessMain> implements IProcessMainService {
}
