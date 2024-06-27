package cc.flyflow.biz.utils;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.vo.PrintDataResultVO;
import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.IBaseEnum;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.nio.charset.Charset;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 打印工具类
 */
@Slf4j
public class PrintUtil {

    public static String fillContent(String content, String currentUserId,
                                     ProcessInstanceRecord processInstanceRecord, Process process,
                                     List<PrintDataResultVO.Approve> approveList,String tenantId){

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUserDto = ApiStrategyFactory.getStrategy().getUser(starterUserId, null);
        //流程打印 是根据流程实例 用户选择的部门来打印
        List<DeptDto> deptDtoList =
                ApiStrategyFactory.getStrategy().getDeptList(CollUtil.newArrayList(processInstanceRecord.getMainDeptId()));


        Document doc = Jsoup.parse(content);
        {
            Elements mention = doc.getElementsByAttributeValue("data-w-e-type", "mention");
            for (Element element : mention) {
                String attr = element.attr("data-info");
                Map<Object, Object> jsonObject = JsonUtil.parseObject(URLDecoder.decode(attr, Charset.defaultCharset()));
                String id = MapUtil.getStr(jsonObject,"id");
                String printData = getPrintData(id, userDto, starterUserDto, deptDtoList, processInstanceRecord, process);
                if (printData == null) {
                    printData = "";
                }
                element.html(printData);
            }
        }
        //流程记录
        {
            String s =
                    " <tr>" +
                            "<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>" +
                            "<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td></tr>"
                    ;
            Elements mention = doc.getElementsByAttributeValue("data-w-e-type", "approve-record");
            for (Element element : mention) {

                StrBuilder strBuilder=new StrBuilder();
                for (PrintDataResultVO.Approve approve : approveList) {
                    String format = StrUtil.format(s, approve.getNodeName(), approve.getDesc(), "");
                    strBuilder.append(format);
                }

                String format = StrUtil.format("<table style=\"width: 100%;\">" +
                        "<tbody>" +
                        "<tr>" +
                        "<th colSpan=\"2\" rowSpan=\"1\" width=\"auto\">流程节点</th>" +
                        "</tr>" +

                        "{}</tbody>" +
                        "</table>");
                element.html(StrUtil.format(format,strBuilder.toString()));
            }
        }
        return doc.html();
    }

    public static String getPrintData(String field, UserDto userDto, UserDto startUser,
                                      List<DeptDto> starterDeptDtoList,
                                      ProcessInstanceRecord processInstanceRecord, Process process){
        if(StrUtil.equals("starterName",field)){
            return startUser.getName();
        }
        if(StrUtil.equals("starterDeptName",field)){
            String collect = starterDeptDtoList.stream().map(w -> w.getName()).collect(Collectors.joining(","));
            return collect;
        }
        if(StrUtil.equals("processName",field)){
            return processInstanceRecord.getName();
        }
        if(StrUtil.equals("processBizNo",field)){
            return processInstanceRecord.getProcessInstanceBizCode();
        }
        if(StrUtil.equals("startTime",field)){
            return DateUtil.formatDateTime(processInstanceRecord.getCreateTime());
        }
        if(StrUtil.equals("finishTime",field)){
            return DateUtil.formatDateTime(processInstanceRecord.getEndTime());
        }
        if(StrUtil.equals("printUserName",field)){
            return userDto.getName();
        }
        if(StrUtil.equals("printTime",field)){
            return DateUtil.formatDateTime(new Date());
        }
        if(StrUtil.equals("processStatus",field)){
            return IBaseEnum.getLabelByValue(processInstanceRecord.getStatus(),ProcessInstanceRecordStatusEnum.class);
        }
        if(StrUtil.equals("processResult",field)&&processInstanceRecord.getResult()!=null){
            return IBaseEnum.getLabelByValue(processInstanceRecord.getResult(),ApproveResultEnum.class);
        }

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
        FormItemVO formItemVO = formItemVOS.stream().filter(w -> StrUtil.equals(w.getId(), field)).findFirst().orElse(null);
        if(formItemVO==null){
            return "";
        }
        Map<Object, Object> paramMap=new HashMap<>();
        //表单数据
        if(processInstanceRecord.getStatus()!= ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue()){
            //不是进行中的
            String formData = processInstanceRecord.getFormData();
            Map<Object, Object> jsonObject = JsonUtil.parseObject(formData);
            paramMap.putAll(jsonObject);
        }else{
            Map<String, Object> data = CoreHttpUtil.queryExecutionVariables(processInstanceRecord.getProcessInstanceId()).getData();
            paramMap.putAll(data);

        }
        Object o = paramMap.get(field);
        String s = FormStrategyFactory.getStrategy(formItemVO.getType()).printShow(formItemVO, o);
        if(StrUtil.isBlank(s)){
            return "";
        }
        return s;
    }

}
