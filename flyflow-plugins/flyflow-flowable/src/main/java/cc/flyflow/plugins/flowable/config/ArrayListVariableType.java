package cc.flyflow.plugins.flowable.config;

import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.variable.api.types.ValueFields;
import org.flowable.variable.api.types.VariableType;

import java.util.ArrayList;

/**
 * @className: CustomVariableType
 * @author: xiaoge
 * @date: 2025/11/5 17:34
 * @Version: 1.0
 * @description:
 */
@Slf4j
public class ArrayListVariableType implements VariableType {


    /**
     * name of variable type (limited to 100 characters length)
     */
    @Override
    public String getTypeName() {
        return "arrayList";
    }

    /**
     * <p>
     * Indicates if this variable type supports caching.
     * </p>
     * <p>
     * If caching is supported, the result of {@link #getValue(ValueFields)} is saved for the duration of the session and used for subsequent reads of the variable's value.
     * </p>
     * <p>
     * If caching is not supported, all reads of a variable's value require a fresh call to {@link #getValue(ValueFields)}.
     * </p>
     *
     * @return whether variables of this type are cacheable.
     */
    @Override
    public boolean isCachable() {
        return false;
    }

    /**
     * @param value
     * @return whether this variable type can store the specified value.
     */
    @Override
    public boolean isAbleToStore(Object value) {
        if (value == null) {
            return false;
        }

        if (value instanceof ArrayList<?>) {
            return true;
        }
        return false;
    }

    /**
     * Stores the specified value in the supplied {@link ValueFields}.
     *
     * @param value
     * @param valueFields
     */
    @SneakyThrows
    @Override
    public void setValue(Object value, ValueFields valueFields) {
        if (value != null) {


            ArrayList arrayList= (ArrayList) value;
            if(CollUtil.isEmpty(arrayList)){
                valueFields.setTextValue(JsonUtil.toJSONString(Dict.create().set("empty",true)));

            }else{
                valueFields.setTextValue(JsonUtil.toJSONString(Dict.create().set("empty",false).set("class",arrayList.get(0).getClass().getCanonicalName()).set("value",JsonUtil.toJSONString(value))));

            }


        } else {
            valueFields.setTextValue(null);
        }
    }

    /**
     * @param valueFields
     * @return the value of a variable based on the specified {@link ValueFields}.
     */
    @SneakyThrows
    @Override
    public Object getValue(ValueFields valueFields) {
        if (valueFields.getTextValue() != null) {
            String textValue = valueFields.getTextValue();
            Dict dict = JsonUtil.parseObject(textValue, Dict.class);
            Boolean empty = dict.getBool("empty");
            if(empty){
                return new ArrayList<>();
            }
            String aClass = dict.getStr("class");
            String value = dict.getStr("value");
            return JsonUtil.parseArray(value,Class.forName(aClass));
        }
        return null;
    }
}
