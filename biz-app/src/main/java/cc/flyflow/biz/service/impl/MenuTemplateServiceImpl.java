package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Menu;
import cc.flyflow.biz.entity.MenuTemplate;
import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.MenuTemplateMapper;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class MenuTemplateServiceImpl extends ServiceImpl<MenuTemplateMapper, MenuTemplate> implements IMenuTemplateService {

    @Resource
    private IRoleMenuService roleMenuService;

    /**
     * 复制新租户的菜单
     *
     * @param roleId
     * @param tenantId
     * @return
     */
    @Transactional
    @Override
    public R copyNewTenantMenu(String roleId, String tenantId) {

        IMenuService menuService = SpringUtil.getBean(IMenuService.class);
        List<MenuTemplate> list = this.lambdaQuery().eq(MenuTemplate::getTenant, true).list();

        Map<Long,Long> menuIdMapping=new HashMap<>();
        for (MenuTemplate menuTemplate : list) {



            Long id = DefaultIdentifierGenerator.getInstance().nextId(new Menu());

            menuIdMapping.put(menuTemplate.getId(),id);


        }
        for (MenuTemplate menuTemplate : list) {


            Menu menu = BeanUtil.copyProperties(menuTemplate, Menu.class);
            menu.setTenantId(tenantId);
            menu.setId(menuIdMapping.get(menuTemplate.getId()));
            if(menu.getParentId()!=0) {
                menu.setParentId(menuIdMapping.get(menu.getParentId()));
            }

            menuService.save(menu);

            RoleMenu entity = new RoleMenu();
            entity.setRoleId(roleId);
            entity.setMenuId(menu.getId());
            entity.setTenantId(tenantId);


            roleMenuService.save(entity);
        }

        return R.success();
    }
}
