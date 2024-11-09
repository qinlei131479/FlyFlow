package cc.flyflow.biz;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/5 15:37
 */
@Component
@Slf4j
public class SyncDbData {

    @Resource
    private RedisTemplate redisTemplate;


    @PostConstruct
    public void init(){

//
//        Map<String, IService> beansOfType = SpringUtil.getBeansOfType(IService.class);
//
//        for (Map.Entry<String, IService> entry : beansOfType.entrySet()) {
//            IService value = entry.getValue();
//
//            List list = value.list();
//
//            redisTemplate.opsForHash().put("dbdata",entry.getKey(),list);
//
////            List list = (List) redisTemplate.opsForHash().get("dbdata", entry.getKey());
//
//
//            if(!list.isEmpty()){
////                DynamicDataSourceContextHolder.push("dm");//手动切换
////                value.lambdaUpdate().remove();
////                value.saveBatch(list);
////                DynamicDataSourceContextHolder.push("mysql");//手动切换
//            }
//        }




    }

}
