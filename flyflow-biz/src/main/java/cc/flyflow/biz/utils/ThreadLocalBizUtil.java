package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.*;
import cc.flyflow.common.dto.SimpleApproveDescDto;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.hutool.core.convert.Convert;

import java.util.List;
import java.util.Map;

public class ThreadLocalBizUtil {


    public static void putUserId(String userId) {
        ThreadLocalUtil.put("currentUserId", userId);
    }

    public static void putTokenValue(String userId) {
        ThreadLocalUtil.put("tokenValue", userId);
    }

    public static String getTokenValue() {
        Object o = ThreadLocalUtil.get("tokenValue");
        return Convert.toStr(o);
    }
    public static String getUserId() {
        Object o = ThreadLocalUtil.get("currentUserId");
        return Convert.toStr(o);
    }

    public static void putProcessInstanceApproveDesc(Map<String, List<SimpleApproveDescDto>> map) {
        ThreadLocalUtil.put("processInstanceApproveDesc", map);
    }


    public static Map<String, List<SimpleApproveDescDto>> getProcessInstanceApproveDesc() {
        Object o = ThreadLocalUtil.get("processInstanceApproveDesc");
        if(o==null){
            return null;
        }
        return (Map<String, List<SimpleApproveDescDto>>) o;
    }

    public static void putProcessInstanceRecord(ProcessInstanceRecord processInstanceRecord) {
        ThreadLocalUtil.put("processInstanceRecord", processInstanceRecord);
    }

    public static ProcessInstanceRecord getProcessInstanceRecord() {
        Object o = ThreadLocalUtil.get("processInstanceRecord");
        return o == null ? null : (ProcessInstanceRecord) o;
    }

    public static void putProcessInstanceNodeRecordList(List<ProcessInstanceNodeRecord> processInstanceNodeRecordList) {
        ThreadLocalUtil.put("processInstanceNodeRecordList", processInstanceNodeRecordList);
    }

    public static List<ProcessInstanceNodeRecord> getProcessInstanceNodeRecordList() {
        Object o = ThreadLocalUtil.get("processInstanceNodeRecordList");
        return o == null ? null : (List<ProcessInstanceNodeRecord>) o;
    }

    public static void putProcessInstanceAssignUserRecordList(List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList) {
        ThreadLocalUtil.put("processInstanceAssignUserRecordList", processInstanceAssignUserRecordList);
    }

    public static List<ProcessInstanceAssignUserRecord> getProcessInstanceAssignUserRecordList() {
        Object o = ThreadLocalUtil.get("processInstanceAssignUserRecordList");
        return o == null ? null : (List<ProcessInstanceAssignUserRecord>) o;
    }
    public static void putProcessInstanceAssignUserExceptionRecordList(List<ProcessInstanceAssignUserExceptionRecord> processInstanceAssignUserRecordList) {
        ThreadLocalUtil.put("processInstanceAssignUserExceptionRecordList", processInstanceAssignUserRecordList);
    }

    public static List<ProcessInstanceAssignUserExceptionRecord> getProcessInstanceAssignUserExceptionRecordList() {
        Object o = ThreadLocalUtil.get("processInstanceAssignUserExceptionRecordList");
        return o == null ? null : (List<ProcessInstanceAssignUserExceptionRecord>) o;
    }

    public static void putProcessInstanceCopyList(List<ProcessInstanceCopy> processInstanceCopyList) {
        ThreadLocalUtil.put("processInstanceCopyList", processInstanceCopyList);
    }

    public static List<ProcessInstanceCopy> getProcessInstanceCopyList() {
        Object o = ThreadLocalUtil.get("processInstanceCopyList");
        return o == null ? null : (List<ProcessInstanceCopy>) o;
    }

}
