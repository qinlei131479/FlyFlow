package cc.flyflow.web.controller;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.service.ISignatureRecordService;
import cc.flyflow.biz.utils.ImgUtil;
import cc.flyflow.biz.utils.SealUtil;
import cc.flyflow.biz.vo.seal.SealCircle;
import cc.flyflow.biz.vo.seal.SealConfiguration;
import cc.flyflow.biz.vo.seal.SealFont;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.SelectValue;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.awt.*;
import java.util.List;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("test")
public class TestController {

    @Resource
    private IFileService fileService;
    @Resource
    private ISignatureRecordService signatureRecordService;

    @PostMapping("queryAsyncCascadeOptionsList")
    public Object queryAsyncCascadeOptionsList(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));

        String parentId = MapUtil.getStr(map, "parentId");

        Dict c1 = Dict.create().set("key", "0101").set("label", "青岛市").set("leaf",true);
        Dict c2 = Dict.create().set("key", "0102").set("label", "济南市").set("leaf",true);


        Dict p1 = Dict.create().set("key", "01").set("label", "山东省").set("leaf", false);

        if(StrUtil.isBlank(parentId)){
            return R.success(CollUtil.newArrayList(p1));
        }

        return R.success(CollUtil.newArrayList(c1,c2));
    }
    @PostMapping("queryAsyncCascadeOptionsList1")
    public Object queryAsyncCascadeOptionsList1(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));

        String parentId = MapUtil.getStr(map, "parentId");

        Dict c1 = Dict.create().set("key", "01011").set("label", "青岛市1").set("leaf",true);
        Dict c2 = Dict.create().set("key", "01021").set("label", "济南市1").set("leaf",true);


        Dict p1 = Dict.create().set("key", "011").set("label", "山东省1").set("leaf", false);

        if(StrUtil.isBlank(parentId)){
            return R.success(CollUtil.newArrayList(p1));
        }

        return R.success(CollUtil.newArrayList(c1,c2));
    }

    @PostMapping("queryRemoteCascadeOptionsList2")
    public Object queryRemoteCascadeOptionsList2(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));


        Dict c1 = Dict.create().set("key", "0101").set("label", "青岛市").set("pkey","01");
        Dict c2 = Dict.create().set("key", "0102").set("label", "济南市").set("pkey","01");


        Dict p1 = Dict.create().set("key", "01").set("label", "山东省");


        return R.success(CollUtil.newArrayList(p1,c1,c2));
    }
    @PostMapping("queryRemoteCascadeOptionsList3")
    public Object queryRemoteCascadeOptionsList3(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));


        Dict c1 = Dict.create().set("key1", "0101").set("label1", "青岛市1").set("pkey1","01");
        Dict c2 = Dict.create().set("key1", "0102").set("label1", "济南市1").set("pkey1","01");


        Dict p1 = Dict.create().set("key1", "01").set("label1", "山东省1");


        return R.success(CollUtil.newArrayList(p1,c1,c2));
    }

    @PostMapping("queryApproveUserList")
    public List<NodeUser> queryApproveUserList(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));

        NodeUser nodeUser = NodeUser.builder().id("13").name("張三").build();

        return CollUtil.newArrayList(nodeUser);
    }


    @PostMapping("checkCondition")
    public Boolean checkCondition(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));
        return true;
    }

    @PostMapping("triggerTest")
    public Dict triggerTest(@RequestBody Map map){
        log.info("参数值：{}",JsonUtil.toJSONString(map));

        Dict set = Dict.create()
                .set("number",RandomUtil.randomNumbers(5))
                .set("obj", Dict.create().set("value", IdUtil.fastSimpleUUID()));
        return set;
    }


    /**
     * 签署合同返回签章列表
     * @param map
     * @return
     */
    @PostMapping("/getContractSignatureList")
    public Object getContractSignatureList(@RequestBody Map map){

        String userId = MapUtil.getStr(map, "currentUserId");


        List list=new ArrayList();

        {

            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
            SealFont font = new SealFont();
            font.setFontSize(120).setBold(true).setFontText(user.getName());

            String s=StrUtil.format("/tmp/{}.png",IdUtil.fastSimpleUUID());

            SealUtil.buildAndStorePersonSeal(300,16,font,"",s);
            String url = fileService.save(FileUtil.readBytes(s), FileUtil.getName(s)).getData();
            Dict set = Dict.create().set("url", url).set("title", "个人章");
            list.add(set);
        }
        {

            String s = ImgUtil.buildDateImg(DateUtil.format(new Date(),"yyyy年MM月dd日"));
            String url = fileService.save(FileUtil.readBytes(s), FileUtil.getName(s)).getData();
            Dict set = Dict.create().set("url", url).set("title", "日期");
            list.add(set);

        }
        {

            /**
             * 印章配置文件
             */
            SealConfiguration configuration = new SealConfiguration();

            /**
             * 主文字
             */
            SealFont mainFont = new SealFont();
            mainFont.setBold(true);
            mainFont.setFontFamily("楷体");
            mainFont.setMarginSize(10);
            /**************************************************/
            mainFont.setFontText("青岛小哥软件开发有限责任公司");
            mainFont.setFontSize(35);
            mainFont.setFontSpace(35.0);
            /**************************************************/
            //mainFont.setFontText("ZHITUWANG CO.LTDECIDDO SH  NANNINGSHI");
            //mainFont.setFontSize(20);
            //mainFont.setFontSpace(15.0);
            /**************************************************/
//            mainFont.setFontText("青岛小哥软件有限责任公司");
//            mainFont.setFontSize(25);
//            mainFont.setFontSpace(12.0);

            /**
             * 副文字
             */
            SealFont viceFont = new SealFont();
            viceFont.setBold(true);
            viceFont.setFontFamily("宋体");
            viceFont.setMarginSize(5);
            /**************************************************/
            viceFont.setFontText("1234567890");
            viceFont.setFontSize(13);
            viceFont.setFontSpace(12.0);
            /**************************************************/
//            viceFont.setFontText("正版认证");
//            viceFont.setFontSize(22);
//            viceFont.setFontSpace(12.0);

            /**
             * 中心文字
             */
            SealFont centerFont = new SealFont();
            centerFont.setBold(true);
            centerFont.setFontFamily("宋体");
            /**************************************************/
            centerFont.setFontText("★");
            centerFont.setFontSize(100);
            /**************************************************/
            //centerFont.setFontText("淘宝欢乐\n制图网淘宝\n专用章");
            //centerFont.setFontSize(20);
            /**************************************************/
//            centerFont.setFontText("123456789012345");
//            centerFont.setFontSize(20);
            /**************************************************/
//            centerFont.setFontText("发货专用");
//            centerFont.setFontSize(25);

            /**
             * 抬头文字
             */
            SealFont titleFont = new SealFont();
            titleFont.setBold(true);
            titleFont.setFontFamily("宋体");
            titleFont.setFontSize(22);
            /**************************************************/
            titleFont.setFontText("");
            titleFont.setMarginSize(68);
            titleFont.setFontSpace(10.0);
            /**************************************************/
//            titleFont.setFontText("正版认证");
//            titleFont.setMarginSize(68);
//            titleFont.setMarginSize(27);

            /**
             * 添加主文字
             */
            configuration.setMainFont(mainFont);
            /**
             * 添加副文字
             */
            configuration.setViceFont(viceFont);
            /**
             * 添加中心文字
             */
            configuration.setCenterFont(centerFont);
            /**
             * 添加抬头文字
             */
            configuration.setTitleFont(titleFont);

            /**
             * 图片大小
             */
            configuration.setImageSize(300);
            /**
             * 背景颜色
             */
            configuration.setBackgroudColor(Color.RED);
            /**
             * 边线粗细、半径
             */
            configuration.setBorderCircle(new SealCircle(3, 140, 140));
//            configuration.setBorderCircle(new SealCircle(3, 140, 100));
            /**
             * 内边线粗细、半径
             */
//            configuration.setBorderInnerCircle(new SealCircle(1, 135, 135));
//            configuration.setBorderInnerCircle(new SealCircle(1, 135, 95));
            /**
             * 内环线粗细、半径
             */
//            configuration.setInnerCircle(new SealCircle(2, 105, 105));
//            configuration.setInnerCircle(new SealCircle(2, 85, 45));

            String s=StrUtil.format("/tmp/{}.png",IdUtil.fastSimpleUUID());

            SealUtil.buildAndStoreSeal(configuration,s);

            String url = fileService.save(FileUtil.readBytes(s), FileUtil.getName(s)).getData();

            Dict set = Dict.create().set("url", url).set("title", "公章");
            list.add(set);

        }
        List<SignatureRecord> signatureRecordList = signatureRecordService.lambdaQuery().eq(SignatureRecord::getUserId, userId)
                .orderByDesc(SignatureRecord::getCreateTime)
                .list();
        if (CollUtil.isNotEmpty(signatureRecordList)) {
            SignatureRecord signatureRecord = signatureRecordList.get(0);


            Dict set = Dict.create().set("url", signatureRecord.getUrl()).set("title", "个人签字");
            list.add(set);



        }
        return list;
    }


    @PostMapping("getContract")
    public Object getContract(@RequestBody String s,@RequestHeader(required = false) String b){

        return Dict.create().set("url","http://127.0.0.1:26859/file/show/2023-12-03/6b974ce219494477bcc6905b12783c88.pdf");
    }

    @PostMapping("dynamicForm2")
    public Object dynamicForm2(@RequestBody String s,@RequestHeader(required = false) String b){
        log.info("收到动态表单数据2：{} {}",s,b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        Integer number = MapUtil.getInt(jsonObject,"number");

        if(number==null){
            data.put("value","");
            return data;
        }


        if(number==10){
            data.put("value","QWE");
            return data;
        }


        return  (data);
    }

    @PostMapping("dynamicForm1")
    public Object dynamicForm1(@RequestBody String s,@RequestHeader(required = false) String b){
        log.info("收到动态表单数据1：{} {}",s,b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        Integer number = MapUtil.getInt(jsonObject,"number");
        String selectVal = MapUtil.getStr(jsonObject,"selectVal");
        if(number==null){
            data.put("perm","H");
            return data;
        }
        data.put("perm","E");
        List<SelectValue> selectValueList=new ArrayList<>();
        if(StrUtil.isNotBlank(selectVal)){
            List<SelectValue> t = JsonUtil.parseArray(selectVal, SelectValue.class);
            selectValueList.addAll(t);
        }
        if(number>10){
            data.put("value","");
            List list=new ArrayList();
            {
                Dict set = Dict.create().set("key", "a1").set("value", "水电费");
                list.add(set);
            }
            if(selectValueList.stream().filter(w->StrUtil.equals(w.getKey(),"a1")).count()>0){
                data.put("value",selectValueList);

            }
            data.put("options",list);
        }else{
            data.put("value","");
            List list=new ArrayList();
            {
                Dict set = Dict.create().set("key", "a2").set("value", "推荐人体");
                list.add(set);
            }
            if(selectValueList.stream().filter(w->StrUtil.equals(w.getKey(),"a2")).count()>0){
                data.put("value",selectValueList);

            }
            data.put("options",list);
        }


        return  (data);
    }

    @PostMapping("dynamicForm")
    public Object dynamicForm(@RequestBody String s,@RequestHeader(required = false) String b){
        log.info("收到动态表单数据：{} {}",s,b);
        HashMap<Object, Object> data = new HashMap<>();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(s);
        String startDateTime = MapUtil.getStr(jsonObject,"startDateTime");
        String endDateTime = MapUtil.getStr(jsonObject,"endDateTime");
        if(StrUtil.isBlank(startDateTime)){
                data.put("hourPerm","H");
                data.put("endDatePerm","H");
                data.put("endDateRequire",false);
            data.put("hourRequire",false);

        }else if(StrUtil.isBlank(endDateTime)){
            data.put("hourPerm","H");
            data.put("endDatePerm","E");
            data.put("endDateRequire",true);
            data.put("hourRequire",false);

            data.put("endDateMin", DateUtil.parseDateTime(startDateTime));
        }else{
            data.put("hourPerm","R");
            data.put("hourRequire",true);

            data.put("hourNum",DateUtil.between(DateUtil.parseDateTime(startDateTime)
            ,DateUtil.parseDateTime(endDateTime),
                    DateUnit.HOUR
            ));
            data.put("endDatePerm","E");
            data.put("endDateRequire",true);
            data.put("endDateMin", DateUtil.parseDateTime(startDateTime));
        }


        return  (data);
    }

    @PostMapping("check")
    public Object check(@RequestBody String s,@RequestHeader(required = false) String b){
        log.info("收到前置检查：{} {}",s,b);
        return R.success("参数校验失败");
    }


    @PostMapping("notify")
    public Object notify(@RequestBody String s,@RequestHeader(required = false) String b){
        log.info("收到通知：{} {}",s,b);
        return Dict.create().set("a","123");
    }

    @PostMapping("trigger")
    public Object trigger(@RequestBody String s){
        log.info("收到触发器：{}",s);

      return  Dict.create().set("ok",true).set("data",Dict.create().set("rty", IdUtil.fastSimpleUUID()));
    }


    @PostMapping("test1")
    public Object test1(@RequestBody Map jsonObject){
        Dict set = Dict.create().set("ok", true).set("data", Dict.create().set("a", 12));
        return set;
    }

    @PostMapping("getTestSelectOptions")
    public Object getTestSelectOptions(){


        List list =new ArrayList();

        {
            Dict set = Dict.create().set("key", 1).set("value", "aaaa");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key", "2").set("value", "bbbb");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key", "3").set("value", RandomUtil.randomString(5));
            list.add(set);
        }
        return list;

    }

    @PostMapping("getTestSelectOptions1")
    public Object getTestSelectOptions1(){


        List list =new ArrayList();

        {
            Dict set = Dict.create().set("key", 1).set("value", "aaaa1");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key", "2").set("value", "bbbb1");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key", "4").set("value", RandomUtil.randomString(5));
            list.add(set);
        }
        return list;

    }
    @PostMapping("getTestSelectOptions2")
    public Object getTestSelectOptions2(){


        List list =new ArrayList();

        {
            Dict set = Dict.create().set("key1", 1).set("value1", "aaaa1");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key1", "2").set("value1", "bbbb1");
            list.add(set);
        }

        {
            Dict set = Dict.create().set("key1", "4").set("value1", RandomUtil.randomString(5));
            list.add(set);
        }
        return R.success(list);

    }

}
