package cc.flyflow.biz.utils;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TableLayoutFormUtil {

    public static int getTdWidth(int x, int y, FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();
        Integer num = formItemVO.getProps().getNum();

        List<Integer> colWidthRate = props.getColWidthRate();
        if (CollUtil.isEmpty(colWidthRate)) {
            colWidthRate = new ArrayList<>();
            for (int i = 0; i < num; i++) {
                colWidthRate.add(1);
            }
        }
        int sumNum = colWidthRate.stream().mapToInt(Integer::intValue).sum();

        List<Integer> rateArr = new ArrayList<>();

        int idx = 0;
        for (Integer a : colWidthRate) {
            if (idx < colWidthRate.size() - 1) {
                rateArr.add(((100 * a) / sumNum));
            } else {
                rateArr.add((100 - (rateArr.stream().mapToInt(Integer::intValue).sum())));
            }
            idx++;
        }
        Map<String, String> value = getPositionObj(formItemVO);
        List<String> rpList = new ArrayList<>();
        for (Map.Entry<String, String> entry : value.entrySet()) {
            if (entry.getKey().equals(x + "," + y)) {
                rpList.add(entry.getKey());
            }
        }

        Set<Integer> xArr = new HashSet<>();
        for (String s : rpList) {
            xArr.add(Integer.parseInt(CharSequenceUtil.split(s, ",").get(0)));
        }

        return xArr.stream().mapToInt(w -> rateArr.get(w).intValue()).sum();

    }

    public static Map<String, String> getPositionObj(FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();
        Object oriForm = props.getOriForm();
        List<List<List<FormItemVO>>> listOri = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
        });
        List<FormItemVO> fList = new ArrayList<>();
        for (List<List<FormItemVO>> lists : listOri) {
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {

                    fList.add(itemVO);

                }
            }
        }
        Integer yLength = props.getRowNum();
        Integer xLength = props.getNum();

        Map<String, String> positionObj = new HashMap<>();
        for (int i = 0; i < yLength; i++) {
            for (int j = 0; j < xLength; j++) {
                positionObj.put(j + "," + i, "");
            }
        }

        int fidx = 0;
        for (int y = 0; y < yLength; y++) {
            int fx = 0;
            for (int x = 0; x < xLength; x++) {
                String element = positionObj.get(x + "," + y);
                if (CharSequenceUtil.isNotBlank(element)) {
                    //标记过了
                    continue;
                }
                FormItemVO itemVO = fList.get(fidx);
                for (int i = 0; i < itemVO.getColSpan(); i++) {
                    for (int j = 0; j < itemVO.getRowSpan(); j++) {
                        positionObj.put(x + i + "," + (y + j), fx + "," + y);
                    }
                }
                fx++;
                fidx++;
            }
        }

        return positionObj;

    }

}
