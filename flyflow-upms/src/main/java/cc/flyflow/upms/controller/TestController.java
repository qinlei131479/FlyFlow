package cc.flyflow.upms.controller;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("test")
public class TestController {


    @PostMapping("imgReg")
    public Object imgReg(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));


        return R.success(Dict.create().set("name", "张三"+RandomUtil.randomInt(1,100)).set("code","430923201711078133"));
    }
    @PostMapping("queryAsyncCascadeOptionsList")
    public Object queryAsyncCascadeOptionsList(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));

        String parentId = MapUtil.getStr(map, "parentId");

        Dict c11 = Dict.create().set("key", "010101").set("label", "胶州市").set("leaf", true);
        Dict c12 = Dict.create().set("key", "010102").set("label", "平度市").set("leaf", true);


        Dict c1 = Dict.create().set("key", "0101").set("label", "青岛市").set("leaf", false);
        Dict c2 = Dict.create().set("key", "0102").set("label", "济南市").set("leaf", true);


        Dict p1 = Dict.create().set("key", "01").set("label", "山东省").set("leaf", false);

        if (CharSequenceUtil.isBlank(parentId)) {
            return R.success(CollUtil.newArrayList(p1));
        }

        if(MapUtil.getStr(map,"parentId").equals("0101")){
            return R.success(CollUtil.newArrayList(c11, c12));
        }

        if(MapUtil.getStr(map,"parentId").equals("01")){
            return R.success(CollUtil.newArrayList(c1, c2));

        }

        return R.success(CollUtil.newArrayList());

    }

    @PostMapping("queryAsyncCascadeOptionsList1")
    public Object queryAsyncCascadeOptionsList1(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));

        String parentId = MapUtil.getStr(map, "parentId");

        Dict c1 = Dict.create().set("key", "01011").set("label", "青岛市1").set("leaf", true);
        Dict c2 = Dict.create().set("key", "01021").set("label", "济南市1").set("leaf", true);


        Dict p1 = Dict.create().set("key", "011").set("label", "山东省1").set("leaf", false);

        if (CharSequenceUtil.isBlank(parentId)) {
            return R.success(CollUtil.newArrayList(p1));
        }

        return R.success(CollUtil.newArrayList(c1, c2));
    }

    @PostMapping("queryRemoteCascadeOptionsList2")
    public Object queryRemoteCascadeOptionsList2(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));


        Dict c1 = Dict.create().set("key", "0101").set("label", "青岛市").set("pkey", "01");
        Dict c2 = Dict.create().set("key", "0102").set("label", "济南市").set("pkey", "01");


        Dict p1 = Dict.create().set("key", "01").set("label", "山东省");


        return R.success(CollUtil.newArrayList(p1, c1, c2));
    }

    @PostMapping("queryRemoteCascadeOptionsList3")
    public Object queryRemoteCascadeOptionsList3(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));


        Dict c1 = Dict.create().set("key1", "0101").set("label1", "青岛市1").set("pkey1", "01");
        Dict c2 = Dict.create().set("key1", "0102").set("label1", "济南市1").set("pkey1", "01");


        Dict p1 = Dict.create().set("key1", "01").set("label1", "山东省1");


        return R.success(CollUtil.newArrayList(p1, c1, c2));
    }

    @PostMapping("queryApproveUserList")
    public List<NodeUser> queryApproveUserList(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));

        NodeUser nodeUser = NodeUser.builder().id("225179799905607680").name("段博雅").build();

        return CollUtil.newArrayList(nodeUser);
    }


    @PostMapping("checkCondition")
    public Boolean checkCondition(@RequestBody Map map) {
        log.info("参数值：{}", JsonUtil.toJSONString(map));
        return true;
    }

    @PostMapping("triggerTest")
    public R<Object> triggerTest(@RequestBody Map<String, Object> map, @RequestHeader Map<String, Object> headermap) {
        log.info("参数值：{} ", JsonUtil.toJSONString(map) );
        log.info("请求头：{}", JsonUtil.toJSONString(headermap));

        return R.success();
    }


    @PostMapping("dynamicForm2")
    public Object dynamicForm2(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到动态表单数据2：{} {}", s, b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        Integer number = MapUtil.getInt(jsonObject, "number");

        if (number == null) {
            data.put("value", "");
            return data;
        }


        if (number == 10) {
            data.put("value", "QWE");
            return data;
        }


        return (data);
    }

    @PostMapping("dynamicForm1")
    public Object dynamicForm1(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到动态表单数据1：{} {}", s, b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        Integer number = MapUtil.getInt(jsonObject, "number");
        String selectVal = MapUtil.getStr(jsonObject, "selectVal");
        if (number == null) {
            data.put("perm", "H");
            return data;
        }
        data.put("perm", "E");
        List<SelectValue> selectValueList = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(selectVal)) {
            List<SelectValue> t = JsonUtil.parseArray(selectVal, SelectValue.class);
            selectValueList.addAll(t);
        }
        if (number > 10) {
            data.put("value", "");
            List list = new ArrayList();
            {
                Dict set = Dict.create().set("key", "a1").set("value", "水电费");
                list.add(set);
            }
            if (selectValueList.stream().filter(w -> CharSequenceUtil.equals(w.getKey(), "a1")).count() > 0) {
                data.put("value", selectValueList);

            }
            data.put("options", list);
        } else {
            data.put("value", "");
            List list = new ArrayList();
            {
                Dict set = Dict.create().set("key", "a2").set("value", "推荐人体");
                list.add(set);
            }
            if (selectValueList.stream().filter(w -> CharSequenceUtil.equals(w.getKey(), "a2")).count() > 0) {
                data.put("value", selectValueList);

            }
            data.put("options", list);
        }


        return (data);
    }

    @PostMapping("dynamicForm")
    public Object dynamicForm(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到动态表单数据：{} {}", s, b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        String startDateTime = MapUtil.getStr(jsonObject, "startDateTime");
        String endDateTime = MapUtil.getStr(jsonObject, "endDateTime");
        if (CharSequenceUtil.isBlank(startDateTime)) {
            data.put("hourPerm", "H");
            data.put("endDatePerm", "H");
            data.put("endDateRequire", false);
            data.put("hourRequire", false);

        } else if (CharSequenceUtil.isBlank(endDateTime)) {
            data.put("hourPerm", "H");
            data.put("endDatePerm", "E");
            data.put("endDateRequire", true);
            data.put("hourRequire", false);

            data.put("endDateMin", DateUtil.parseDateTime(startDateTime));
        } else {
            data.put("hourPerm", "R");
            data.put("hourRequire", true);

            data.put("hourNum", DateUtil.between(DateUtil.parseDateTime(startDateTime)
                    , DateUtil.parseDateTime(endDateTime),
                    DateUnit.HOUR
            ));
            data.put("endDatePerm", "E");
            data.put("endDateRequire", true);
            data.put("endDateMin", DateUtil.parseDateTime(startDateTime));
        }


        return (data);
    }

    @PostMapping("check")
    public Object check(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到前置检查：{} {}", s, b);
        return R.success();
    }
    @PostMapping("initForm")
    public Object initForm(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到前置检查：{} {}", s, b);
        return R.success(Dict.create().set("aa", DateUtil.formatDateTime(new Date())));
    }


    @PostMapping("notify")
    public Object notify(@RequestBody String s, @RequestHeader(required = false) String b) {
        log.info("收到通知：{} {}", s, b);
//        return Dict.create().set("a", "123");
//        return R.fail("测试失败");
        return R.success(Dict.create().set("aa",DateUtil.formatDateTime(new Date())));
    }

    @PostMapping("trigger")
    public Object trigger(@RequestBody String s, @RequestHeader Map<String, Object> headermap) {
        log.info("收到触发器：{}  {}", s, headermap);


        return Dict.create().set("ok", true).set("data", Dict.create().set("rty", IdUtil.fastSimpleUUID()));
    }


    @PostMapping("test1")
    public Object test1(@RequestBody Map<String, Object> jsonObject) {
        return Dict.create().set("ok", true).set("data", Dict.create().set("a", 12));
    }

    @PostMapping("getTestSelectOptions")
    public Object getTestSelectOptions() {


        List<Object> list = new ArrayList<>();


        Dict set1 = Dict.create().set("key", 1).set("value", "aaaa");
        list.add(set1);

        Dict set2 = Dict.create().set("key", "2").set("value", "bbbb");
        list.add(set2);

        Dict set3 = Dict.create().set("key", "3").set("value", RandomUtil.randomString(5));
        list.add(set3);

        return list;

    }

    @PostMapping("getTestSelectOptions1")
    public Object getTestSelectOptions1() {


        List<Object> list = new ArrayList<>();

        Dict set1 = Dict.create().set("key", 1).set("value", "aaaa1");
        list.add(set1);


        Dict set2 = Dict.create().set("key", "2").set("value", "bbbb1");
        list.add(set2);

        Dict set3 = Dict.create().set("key", "4").set("value", RandomUtil.randomString(5));
        list.add(set3);

        return list;

    }

    @PostMapping("getTestSelectOptions2")
    public Object getTestSelectOptions2(@RequestBody Map<String, Object> map) {


        List<Object> list = new ArrayList<>();

        for (int k = 0; k < 100; k++) {
            Dict set = Dict.create().set("key1", k).set("value1", "值" + k);
            list.add(set);
        }


        return R.success(list);

    }

    /**
     * 查询项目列表
     *
     * @return
     */
    @PostMapping("getProjectList")
    public R<Object> getProjectList() {


        List<Object> list = new ArrayList<>();

        for (int k = 0; k < 10; k++) {
            Dict set = Dict.create().set("key1", k).set("value1", "项目" + k);
            list.add(set);
        }


        return R.success(list);

    }

    @PostMapping("remoteUser")
    public Object remoteUser(@RequestBody Object b) {
        NodeUser nodeUser = NodeUser.builder().id("225179799905607680").name("段博雅").build();
        return CollUtil.newArrayList(nodeUser);
    }

    /**
     * 根据项目变化 触发智能联动  来查询数据
     *
     * @param dict
     * @return
     */
    @PostMapping("manager")
    public Object manager(@RequestBody Dict dict) {

        //从参数里取出来项目信息

        //或许可以根据这个项目id 查询出项目下的人员信息

        //模拟用户id集合
        ArrayList<String> userIdList = CollUtil.newArrayList("225179801864347648", "225179803164581888", "225179803680481280", "225180620428836864", "225180621703905280");

        //先选择一个项目经理 随机选一个当项目经理
        int projectManagerUserIdIndex = RandomUtil.randomInt(0, 5);

        UserDto projectManageUserDto = ApiStrategyFactory.getStrategy().getUser(userIdList.get(projectManagerUserIdIndex), null);
        NodeUser projectManagerNodeUser = NodeUser.builder().id(projectManageUserDto.getId()).name(projectManageUserDto.getName()).avatar(projectManageUserDto.getAvatarUrl()).type(NodeUserTypeEnum.USER.getValue()).build();

        //选择一个产品经理 随机选一个当产品经理
        int productManagerUserIdIndex = RandomUtil.randomInt(0, 5);

        UserDto productManageUserDto = ApiStrategyFactory.getStrategy().getUser(userIdList.get(productManagerUserIdIndex), null);
        NodeUser productManagerNodeUser = NodeUser.builder().id(productManageUserDto.getId()).name(productManageUserDto.getName()).avatar(productManageUserDto.getAvatarUrl()).type(NodeUserTypeEnum.USER.getValue()).build();

        return Dict.create().set("m1", CollUtil.newArrayList(projectManagerNodeUser)).set("m2", CollUtil.newArrayList(productManagerNodeUser));

    }

}
