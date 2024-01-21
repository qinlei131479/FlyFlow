package com.cxygzl.biz.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.constants.ProcessInstanceRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.ProcessInstanceRecord;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.biz.vo.PrintDataResultVO;
import com.cxygzl.common.constants.ApproveResultEnum;
import com.cxygzl.common.dto.VariableQueryParamDto;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.third.DeptDto;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.common.utils.JsonUtil;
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

/**
 * 打印工具类
 */
@Slf4j
public class PrintUtil {

    public static String fillContent(String content, String currentUserId,
                                     ProcessInstanceRecord processInstanceRecord,Process process,
                                     List<PrintDataResultVO.Approve> approveList){

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId);

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUserDto = ApiStrategyFactory.getStrategy().getUser(starterUserId);
        String deptId = starterUserDto.getDeptId();
        DeptDto dept = ApiStrategyFactory.getStrategy().getDept(deptId);

        Document doc = Jsoup.parse(content);
        {
            Elements mention = doc.getElementsByAttributeValue("data-w-e-type", "mention");
            for (Element element : mention) {
                String attr = element.attr("data-info");
                JSONObject jsonObject = JsonUtil.parseObject(URLDecoder.decode(attr, Charset.defaultCharset()));
                String id = jsonObject.getString("id");
                String printData = getPrintData(id, userDto, starterUserDto, dept, processInstanceRecord, process);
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

    public static String getPrintData(String field, UserDto userDto, UserDto startUser, DeptDto starterDeptDto,
                                      ProcessInstanceRecord processInstanceRecord, Process process){
        if(StrUtil.equals("starterName",field)){
            return startUser.getName();
        }
        if(StrUtil.equals("starterDeptName",field)){
            return starterDeptDto.getName();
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
            return ProcessInstanceRecordStatusEnum.get(processInstanceRecord.getStatus()).getName();
        }
        if(StrUtil.equals("processResult",field)&&processInstanceRecord.getResult()!=null){
            return ApproveResultEnum.get(processInstanceRecord.getResult()).getLabel();
        }

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
        FormItemVO formItemVO = formItemVOS.stream().filter(w -> StrUtil.equals(w.getId(), field)).findFirst().orElse(null);
        if(formItemVO==null){
            return "";
        }
        Map<String, Object> paramMap=new HashMap<>();
        //表单数据
        if(processInstanceRecord.getStatus()!= ProcessInstanceRecordStatusEnum.JXZ.getCode()){
            //不是进行中的
            String formData = processInstanceRecord.getFormData();
            JSONObject jsonObject = JsonUtil.parseObject(formData);
            paramMap.putAll(jsonObject);
        }else{
            VariableQueryParamDto variableQueryParamDto = new VariableQueryParamDto();
            variableQueryParamDto.setExecutionId(processInstanceRecord.getProcessInstanceId());
            Map<String, Object> data = CoreHttpUtil.queryVariables(variableQueryParamDto).getData();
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
