package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.entity.PeopleRelationMain;
import cc.flyflow.upms.service.IPeopleRelationMainService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
