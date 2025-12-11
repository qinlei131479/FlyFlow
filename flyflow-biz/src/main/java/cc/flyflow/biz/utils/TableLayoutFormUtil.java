package cc.flyflow.biz.utils;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.*;

/**
 * @author xiaoge
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TableLayoutFormUtil {
    /**
     * 指定的位置的宽度
     * @param x
     * @param y
     * @param formItemVO
     * @return
     */
    public static int getTdWidth(int x, int y, FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();
        Integer num = formItemVO.getProps().getNum();

        //获取配置的列宽度比例
        List<Integer> colWidthRate = props.getColWidthRate();
        if (CollUtil.isEmpty(colWidthRate)) {
            colWidthRate = new ArrayList<>();
            for (int i = 0; i < num; i++) {
                colWidthRate.add(1);
            }
        }
        //比例总数量
        int sumNum = colWidthRate.stream().mapToInt(Integer::intValue).sum();

        List<Integer> rateArr = new ArrayList<>();

        //根据配置的比例 计算列的百分比
        int idx = 0;
        for (Integer a : colWidthRate) {
            if (idx < colWidthRate.size() - 1) {
                rateArr.add(((100 * a) / sumNum));
            } else {
                rateArr.add((100 - (rateArr.stream().mapToInt(Integer::intValue).sum())));
            }
            idx++;
        }
        //找到实际位置坐标
        Map<String, String> positionMap = getPositionObj(formItemVO);
        List<String> rpList = new ArrayList<>();
        for (Map.Entry<String, String> entry : positionMap.entrySet()) {
            if (entry.getValue().equals(x + "," + y)) {
                rpList.add(entry.getKey());
            }
        }

        Set<Integer> xArr = new HashSet<>();
        for (String s : rpList) {
            xArr.add(Integer.parseInt(CharSequenceUtil.split(s, ",").get(0)));
        }

        return xArr.stream().mapToInt(rateArr::get).sum();

    }

    /**
     * 计算实际位置
     * 因为表格可以合并多列或者多行  根据合并情况计算出来实际坐标
     * @param formItemVO
     * @return key是原始的xy坐标 转成实际的xy坐标
     */
    public static Map<String, String> getPositionObj(FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();
        Object oriForm = props.getOriForm();
        List<List<List<FormItemVO>>> listOri = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<>() {
        });
        //默认所有的有效表单
        List<FormItemVO> fList = new ArrayList<>();
        assert listOri != null;
        for (List<List<FormItemVO>> lists : listOri) {
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {
                    fList.add(itemVO);
                }
            }
        }
        //行数量
        Integer yLength = props.getRowNum();
        //列数量
        Integer xLength = props.getNum();

        Map<String, String> positionObj = new HashMap<>();
        for (int i = 0; i < yLength; i++) {
            for (int j = 0; j < xLength; j++) {
                positionObj.put(j + "," + i, "");
            }
        }

        int fidx = 0;
        //先按行
        for (int y = 0; y < yLength; y++) {
            int fx = 0;
            //再按列
            for (int x = 0; x < xLength; x++) {
                String element = positionObj.get(x + "," + y);
                if (CharSequenceUtil.isNotBlank(element)) {
                    //标记过了
                    continue;
                }
                FormItemVO itemVO = CollUtil.get(fList, fidx);

                int colSpan = Opt.ofNullable(itemVO).map(FormItemVO::getColSpan).orElse(1);

                for (int i = 0; i < colSpan; i++) {

                    int rowSpan = Opt.ofNullable(itemVO).map(FormItemVO::getRowSpan).orElse(1);

                    for (int j = 0; j < rowSpan; j++) {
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
