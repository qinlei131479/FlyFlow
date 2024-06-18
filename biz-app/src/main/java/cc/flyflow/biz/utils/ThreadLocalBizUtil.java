package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.hutool.core.convert.Convert;

import java.util.List;

public class ThreadLocalBizUtil {


    public static void putUserId(String userId) {
        ThreadLocalUtil.put("currentUserId", userId);
    }

    public static String getUserId() {
        Object o = ThreadLocalUtil.get("currentUserId");
        return Convert.toStr(o);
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

    public static void putProcessInstanceCopyList(List<ProcessInstanceCopy> processInstanceCopyList) {
        ThreadLocalUtil.put("processInstanceCopyList", processInstanceCopyList);
    }

    public static List<ProcessInstanceCopy> getProcessInstanceCopyList() {
        Object o = ThreadLocalUtil.get("processInstanceCopyList");
        return o == null ? null : (List<ProcessInstanceCopy>) o;
    }

}
