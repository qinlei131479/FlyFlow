package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.HandleBizPerson;
import cc.flyflow.biz.mapper.HandleBizPersonMapper;
import cc.flyflow.biz.service.IHandleBizPersonService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 9:55
 */
@Service
@Slf4j
public class HandleBizPersonServiceImpl extends ServiceImpl<HandleBizPersonMapper, HandleBizPerson> implements IHandleBizPersonService {
}
