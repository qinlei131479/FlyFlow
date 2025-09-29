package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationBiz;
import cc.flyflow.upms.service.IPeopleRelationBizService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = {"peopleRelationBiz"})
public class PeopleRelationBizController {

    @Resource
    private IPeopleRelationBizService peopleRelationBizService;


    /**
     * 查询列表
     *
     * @return
     */
    @PostMapping("list")
    public R<List<PeopleRelationBiz>> queryList() {
        return peopleRelationBizService.queryList();
    }

    /**
     * 新增
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_biz:add"})
    @PostMapping("add")
    public R<Object> add(@RequestBody PeopleRelationBiz relationBiz) {
        return peopleRelationBizService.add(relationBiz);
    }


    /**
     * 修改
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_biz:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody PeopleRelationBiz relationBiz) {
        return peopleRelationBizService.edit(relationBiz);
    }

    /**
     * 删除
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_biz:delete"})
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody List<String> idList) {
        return peopleRelationBizService.delList(idList);
    }

    /**
     * 获取单条数据
     *
     * @return
     */
    @GetMapping("getOne")
    public R<PeopleRelationBiz> getOne(String code) {
        return peopleRelationBizService.getOne(code);
    }


}
