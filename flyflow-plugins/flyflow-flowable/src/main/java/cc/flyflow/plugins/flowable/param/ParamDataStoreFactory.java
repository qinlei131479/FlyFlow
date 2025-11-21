package cc.flyflow.plugins.flowable.param;

import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ParamDataStoreFactory {

    public static IDataStoreHandler getInstance() {
       return  SpringUtil.getBean(IDataStoreHandler.class);
    }

}
