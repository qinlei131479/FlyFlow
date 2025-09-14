package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.PeopleRelationMain;
import cc.flyflow.biz.service.IPeopleRelationMainService;
import cc.flyflow.common.dto.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping(value = {"peopleRelationMain"})
public class PeopleRelationMainController {

    @Resource
    private IPeopleRelationMainService peopleRelationMainService;




    /**
     * 查询列表
     *
     * @return
     */
    @GetMapping("list")
    public R<List<PeopleRelationMain>> list(String bizCode) {
        return peopleRelationMainService.queryList(bizCode);
    }




}
