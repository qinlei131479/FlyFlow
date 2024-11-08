package cc.flyflow.biz.config;

import cc.flyflow.common.utils.TenantUtil;
import com.mybatisflex.core.tenant.TenantFactory;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/6 8:46
 */
public class MyTenantFactory implements TenantFactory {

    @Override
    public Object[] getTenantIds(){

        String s = TenantUtil.get();
        return new Object[]{s};
    }

}
