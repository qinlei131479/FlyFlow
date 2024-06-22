package cc.flyflow.core.param;

import cn.hutool.extra.spring.SpringUtil;

public class ParamDataStoreFactory {

    public static IDataStoreHandler getInstance() {
        IDataStoreHandler bean = SpringUtil.getBean(IDataStoreHandler.class);
        return bean;
    }

}
