package cc.flyflow.biz.utils;

import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.vo.PrintDataResultVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.IBaseEnum;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrBuilder;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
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

import static cc.flyflow.outer.api.constants.FlyFlowConstant.PREFIX_OF_PRINT_TEMPLATE_APPROVE_DESC;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.PREFIX_OF_PRINT_TEMPLATE_FORM;

/**
 * 打印工具类
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PrintUtil {

    public static String fillContent(String content, String currentUserId,
                                     ProcessInstanceRecord processInstanceRecord, Process process,
                                     List<PrintDataResultVO.Approve> approveList) {

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUserDto = ApiStrategyFactory.getStrategy().getUser(starterUserId, null);
        //流程打印 是根据流程实例 用户选择的部门来打印
        List<DeptDto> deptDtoList =
                ApiStrategyFactory.getStrategy().getDeptList(CollUtil.newArrayList(processInstanceRecord.getMainDeptId()));


        Document doc = Jsoup.parse(content);

            Elements mentionOfElements = doc.getElementsByAttributeValue("data-w-e-type", "mention");
            for (Element element : mentionOfElements) {
                String attr = element.attr("data-info");
                Map<Object, Object> jsonObject = JsonUtil.parseObject(URLDecoder.decode(attr, Charset.defaultCharset()));
                String id = MapUtil.getStr(jsonObject, "id");
                String printData = getPrintData(id, userDto, starterUserDto, deptDtoList, processInstanceRecord, process, approveList);
                if (printData == null) {
                    printData = "";
                }
                element.html(printData);
            }

        //流程记录

            String s =
                    " <tr>" +
                            "<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>" +
                            "<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td></tr>";
            Elements mention = doc.getElementsByAttributeValue("data-w-e-type", "approve-record");
            for (Element element : mention) {

                StrBuilder strBuilder = new StrBuilder();
                for (PrintDataResultVO.Approve approve : approveList) {
                    String format = CharSequenceUtil.format(s, approve.getNodeName(), approve.getDesc(), "");
                    strBuilder.append(format);
                }

                String format = CharSequenceUtil.format("<table style=\"width: 100%;\">" +
                        "<tbody>" +
                        "<tr>" +
                        "<th colSpan=\"2\" rowSpan=\"1\" width=\"auto\">流程节点</th>" +
                        "</tr>" +

                        "{}</tbody>" +
                        "</table>");
                element.html(CharSequenceUtil.format(format, strBuilder.toString()));
            }

        return doc.html();
    }

    public static String getPrintData(String field, UserDto userDto, UserDto startUser,
                                      List<DeptDto> starterDeptDtoList,
                                      ProcessInstanceRecord processInstanceRecord, Process process, List<PrintDataResultVO.Approve> approveList) {
        if (CharSequenceUtil.equals("starterName", field)) {
            return startUser.getName();
        }
        if (CharSequenceUtil.equals("starterDeptName", field)) {
            return starterDeptDtoList.stream().map(DeptDto::getName).collect(Collectors.joining(","));
        }
        if (CharSequenceUtil.equals("processName", field)) {
            return processInstanceRecord.getName();
        }
        if (CharSequenceUtil.equals("processBizNo", field)) {
            return processInstanceRecord.getProcessInstanceBizCode();
        }
        if (CharSequenceUtil.equals("startTime", field)) {
            return DateUtil.formatDateTime(processInstanceRecord.getCreateTime());
        }
        if (CharSequenceUtil.equals("finishTime", field)) {
            return DateUtil.formatDateTime(processInstanceRecord.getEndTime());
        }
        if (CharSequenceUtil.equals("printUserName", field)) {
            return userDto.getName();
        }
        if (CharSequenceUtil.equals("printTime", field)) {
            return DateUtil.formatDateTime(new Date());
        }
        if (CharSequenceUtil.equals("processStatus", field)) {
            return IBaseEnum.getLabelByValue(processInstanceRecord.getStatus(), ProcessInstanceRecordStatusEnum.class);
        }
        if (CharSequenceUtil.equals("processResult", field) && processInstanceRecord.getResult() != null) {
            return IBaseEnum.getLabelByValue(processInstanceRecord.getResult(), ApproveResultEnum.class);
        }


        if (CharSequenceUtil.startWith(field, PREFIX_OF_PRINT_TEMPLATE_APPROVE_DESC)) {
            //审批意见
            String nodeId = CharSequenceUtil.subAfter(field, StringPool.PIPE, false);
            List<PrintDataResultVO.Approve> commentList = approveList.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getNodeId(), nodeId))
                    .filter(w -> CharSequenceUtil.isNotBlank(w.getComment()))
                    .toList();
            if (CollUtil.isEmpty(commentList)) {
                return "";
            }
            if (commentList.size() == 1) {
                return commentList.get(0).getComment();
            }
            return commentList.stream().map(PrintDataResultVO.Approve::getComment).collect(Collectors.joining("<br/>"));

        }

        String formId;

        if (CharSequenceUtil.startWith(field, PREFIX_OF_PRINT_TEMPLATE_FORM)) {
            formId = CharSequenceUtil.subAfter(field, StringPool.PIPE, false);
        } else {
            formId = field;
        }

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
        FormItemVO formItemVO = formItemVOS.stream().filter(w -> CharSequenceUtil.equals(w.getId(), formId)).findFirst().orElse(null);
        if (formItemVO == null) {
            return "";
        }
        Map<Object, Object> paramMap = new HashMap<>();
        //表单数据

        Map<String, Object> data = CoreHttpUtil.queryProcessInstanceVariables(processInstanceRecord.getProcessInstanceId()).getData();
        paramMap.putAll(data);


        Object o = paramMap.get(formId);
        String s = FormStrategyFactory.getStrategy(formItemVO.getType()).printShow(formItemVO, o);
        if (CharSequenceUtil.isBlank(s)) {
            return "";
        }
        return s;
    }

}
