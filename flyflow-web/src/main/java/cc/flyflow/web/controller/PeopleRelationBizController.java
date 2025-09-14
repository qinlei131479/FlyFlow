package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.PeopleRelationBiz;
import cc.flyflow.biz.service.IPeopleRelationBizService;
import cc.flyflow.common.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
    public R add(@RequestBody PeopleRelationBiz relationBiz) {
        return peopleRelationBizService.add(relationBiz);
    }


    /**
     * 修改
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_biz:edit"})
    @PutMapping("edit")
    public R edit(@RequestBody PeopleRelationBiz relationBiz) {
        return peopleRelationBizService.edit(relationBiz);
    }

    /**
     * 删除
     *
     * @return
     */
    @SaCheckPermission({"sys:people_relation_biz:delete"})
    @DeleteMapping("delete")
    public R delete(@RequestBody List<String> idList) {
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
