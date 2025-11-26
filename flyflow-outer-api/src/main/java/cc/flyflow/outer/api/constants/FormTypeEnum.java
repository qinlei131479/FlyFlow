package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * 表单类型枚举
 */
@Getter
@AllArgsConstructor
public enum FormTypeEnum implements IBaseEnum<String> {

    EMPTY("Empty", "空", ""),

    INPUT("Input", "单行文本", ""),
    TEXTAREA("Textarea", "多行文本", ""),
    RICHTEXT("RichText", "富文本", ""),
    WEB("Web", "网页", ""),
    DESCRIPTION("Description", "说明", ""),
    DIVIDE_LINE("DivideLine", "分割线", ""),
    TITLE("Title", "说明", ""),
    AREA("Area", "地区", new HashMap<>()),
    NUMBER("Number", "数字", null),
    DATE("Date", "日期", null),
    DATE_RANGE("DateRange", "日期范围", null),
    DATE_TIME_RANGE("DateTimeRange", "日期时间范围", null),
    TIME_RANGE("TimeRange", "时间范围", null),
    DATE_TIME("DateTime", "日期时间", null),
    LAYOUT("Layout", "明细", new ArrayList<>()),
    CHILD_FORM_LAYOUT("ChildFormLayout", "子表单", new ArrayList<>()),
    SPAN_LAYOUT("SpanLayout", "分栏布局", new ArrayList<>()),
    CARD_LAYOUT("CardLayout", "卡片布局", new ArrayList<>()),
    TABLE_LAYOUT("TableLayout", "表格布局", new ArrayList<>()),
    TIME("Time", "时间", null),
    MONEY("Money", "金额", null),
    SCORE("Score", "评分", null),
    UPLOAD_FILE("UploadFile", "文件", new ArrayList<>()),
    UPLOAD_IMAGE("UploadImage", "图片", new ArrayList<>()),
    IMAGE_RECOGNITION("ImageRecognition", "图片识别", new ArrayList<>()),
    SINGLE_SELECT("SingleSelect", "单选", new ArrayList<>()),
    MULTI_SELECT("MultiSelect", "多选", new ArrayList<>()),
    CASCADE("Cascade", "级联", new ArrayList<>()),
    ASYNC_CASCADE("AsyncCascade", "级联-远程", new ArrayList<>()),
    SELECT_DEPT("SelectDept", "单部门", new ArrayList<>()),
    SELECT_USER("SelectUser", "单用户", new ArrayList<>()),
    SELECT_MULTI_DEPT("SelectMultiDept", "多部门", new ArrayList<>()),
    SELECT_MULTI_USER("SelectMultiUser", "多用户", new ArrayList<>()),
    SIGNATURE("Signature", "手写签名", null),
    FORMULA("Formula", "计算公式", null),
    RELATED_PROCESS("RelatedProcess", "关联流程", null),


    ;


    private String value;

    private String label;
    private Object defaultValue;


}
