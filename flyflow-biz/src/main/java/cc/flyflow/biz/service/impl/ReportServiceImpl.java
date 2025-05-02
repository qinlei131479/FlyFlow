package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.service.IReportService;
import cc.flyflow.biz.strategy.report.ReportStrategyFactory;
import cc.flyflow.biz.vo.ExcelPicVo;
import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.constants.IBaseEnum;
import cc.flyflow.common.dto.ProcessInstanceParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.SelectValue;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.poi.excel.ExcelWriter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.PAGE_MAX_COUNT;

@Slf4j
@Service
public class ReportServiceImpl implements IReportService {

    @Resource
    private IProcessService processService;

    @Resource
    private IFileService fileService;




    /**
     * 查询数据列表
     *
     * @param param
     * @return
     */
    @SneakyThrows
    @Override
    public R queryDataList(Map param) {

        String flowId = MapUtil.getStr(param, "flowId");

        Process process = processService.getByFlowId(flowId);


        Integer pageNum = MapUtil.getInt(param, "pageNum");
        Integer pageSize = MapUtil.getInt(param, "pageSize");

        return ReportStrategyFactory.queryDataList(param, process, pageNum, pageSize);
    }


    /**
     * 查询表头
     *
     * @param flowId
     * @return
     */
    @Override
    public R queryHeaderList(String flowId) {

        List headerList = new ArrayList();


        Process process = processService.getByFlowId(flowId);

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        {
            {
                headerList.add(Dict.create()
                        .set("id", "index")
                        .set("name", "序号")
                        .set("type", "index")
                );
            }
            {
                headerList.add(Dict.create()
                        .set("id", "startUserName")
                        .set("name", "发起人")
                        .set("type", "index")
                );
            }
            {
                headerList.add(Dict.create()
                        .set("id", "createTime")
                        .set("name", "发起时间")
                        .set("type", "index")
                );
            }
            {
                headerList.add(Dict.create()
                        .set("id", "finishTime")
                        .set("name", "结束时间")
                        .set("type", "index")
                );
            }
            {
                headerList.add(Dict.create()
                        .set("id", "status")
                        .set("name", "状态")
                        .set("type", "index")
                );
            }
            {
                headerList.add(Dict.create()
                        .set("id", "result")
                        .set("name", "审批结果")
                        .set("type", "index")
                );
            }
            for (FormItemVO formItemVO : formItemVOList) {
                Dict set = Dict.create()
                        .set("id", formItemVO.getId())
                        .set("name", formItemVO.getName())
                        .set("type", formItemVO.getType());
                headerList.add(set);
            }
        }

        return R.success(headerList);
    }

    /**
     * 查询可以显示的查询条件
     *
     * @param flowId
     * @return
     */
    @Override
    public R queryConditionList(String flowId) {


        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程不存在");
        }

        List<FormItemVO> conditionList = new ArrayList();
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        {
            //拼装条件
            {

                FormItemVO formItemVO = new FormItemVO();

                formItemVO.setId("user_id");
                formItemVO.setName("发起人");
                formItemVO.setType(FormTypeEnum.SELECT_MULTI_USER.getValue());


                conditionList.add(formItemVO);
            }
            {
//发起时间

                FormItemVO formItemVO = new FormItemVO();

                formItemVO.setId("create_time");
                formItemVO.setName("发起时间");
                formItemVO.setType(FormTypeEnum.DATE_TIME.getValue());

                conditionList.add(formItemVO);
            }
            {
//结束时间

                FormItemVO formItemVO = new FormItemVO();

                formItemVO.setId("finish_time");
                formItemVO.setName("结束时间");
                formItemVO.setType(FormTypeEnum.DATE_TIME.getValue());

                conditionList.add(formItemVO);
            }

            {

                List<SelectValue> options = new ArrayList();
                for (ProcessInstanceRecordStatusEnum value : ProcessInstanceRecordStatusEnum.values()) {
                    SelectValue selectValue = new SelectValue();
                    selectValue.setKey(String.valueOf(value.getValue()));
                    selectValue.setValue(value.getLabel());
                    options.add(selectValue);
                }
                FormItemVO formItemVO = new FormItemVO();

                formItemVO.setId("status");
                formItemVO.setName("状态");
                formItemVO.setType(FormTypeEnum.MULTI_SELECT.getValue());
                FormItemVO.Props props = new FormItemVO.Props();
                props.setOptions(options);
                formItemVO.setProps(props);
                conditionList.add(formItemVO);

            }


            {
                List<SelectValue> options = new ArrayList();
                for (ApproveResultEnum value : ApproveResultEnum.values()) {
                    SelectValue selectValue = new SelectValue();
                    selectValue.setKey(String.valueOf(value.getValue()));
                    selectValue.setValue(value.getLabel());
                    options.add(selectValue);
                }

                FormItemVO formItemVO = new FormItemVO();

                formItemVO.setId("result");
                formItemVO.setName("审批结果");
                formItemVO.setType(FormTypeEnum.MULTI_SELECT.getValue());
                FormItemVO.Props props = new FormItemVO.Props();
                props.setOptions(options);
                formItemVO.setProps(props);
                conditionList.add(formItemVO);


            }
            for (FormItemVO formItemVO : formItemVOList) {
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getValue()
                )) {
                    //单选多选


                    List<SelectValue> options = new ArrayList();
                    for (ApproveResultEnum value : ApproveResultEnum.values()) {
                        SelectValue selectValue = new SelectValue();
                        selectValue.setKey(String.valueOf(value.getValue()));
                        selectValue.setValue(value.getLabel());
                        options.add(selectValue);
                    }


                    FormItemVO formItemVOTemp = new FormItemVO();

                    formItemVOTemp.setId(formItemVO.getId());
                    formItemVOTemp.setName(formItemVO.getName());
                    formItemVOTemp.setType(FormTypeEnum.MULTI_SELECT.getValue());
                    FormItemVO.Props props = new FormItemVO.Props();
                    props.setOptions(options);
                    formItemVOTemp.setProps(props);
                    conditionList.add(formItemVOTemp);

                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getValue()
                )) {
                    //人员


                    FormItemVO formItemVOTemp = new FormItemVO();

                    formItemVOTemp.setId(formItemVO.getId());
                    formItemVOTemp.setName(formItemVO.getName());
                    formItemVOTemp.setType(FormTypeEnum.SELECT_MULTI_USER.getValue());

                    conditionList.add(formItemVOTemp);

                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_DEPT.getValue()
                )) {
                    //部门


                    FormItemVO formItemVOTemp = new FormItemVO();

                    formItemVOTemp.setId(formItemVO.getId());
                    formItemVOTemp.setName(formItemVO.getName());
                    formItemVOTemp.setType(FormTypeEnum.SELECT_MULTI_DEPT.getValue());

                    conditionList.add(formItemVOTemp);

                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getValue(), FormTypeEnum.DATE_TIME.getValue()

                )) {
                    //日期
                    FormItemVO formItemVOTemp = new FormItemVO();

                    formItemVOTemp.setId(formItemVO.getId());
                    formItemVOTemp.setName(formItemVO.getName());
                    formItemVOTemp.setType(formItemVO.getType());

                    conditionList.add(formItemVOTemp);

                }
            }

        }

        return R.success(conditionList);
    }

    /**
     * 导出数据报表
     *
     * @param param
     * @return
     */
    @SneakyThrows
    @Override
    public R exportDataList(Map param) {

        String flowId = MapUtil.getStr(param, "flowId");

        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程已被删除");
        }

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);


        //记录每个序号占用的行数
        Map<Integer, Integer> indexLengthMap = new HashMap<>();

        int page = 1;
        List records = new ArrayList();

        //合并的数据集合
        Map<Integer, Map<Integer, Integer>> mergeMapList = new HashMap();

        List<ExcelPicVo> excelPicVoList = new ArrayList<>();

        if(true){

            List<String> processInstanceIdList = new ArrayList<>();

            while (true) {

                PageResultDto<Map<String, Object>> pageResultDto = ReportStrategyFactory.queryDataList(param, process,
                        page, PAGE_MAX_COUNT).getData();
                List<Map<String, Object>> dataList = pageResultDto.getRecords();

                if (CollUtil.isEmpty(dataList)) {
                    break;
                }

                List<String> collect = dataList.stream().map(w -> MapUtil.getStr(w, "processInstanceId")).collect(Collectors.toList());
                processInstanceIdList.addAll(collect);
                page++;
            }

            IProcessInstanceService bean = SpringUtil.getBean(IProcessInstanceService.class);
            ProcessInstanceParamDto processInstanceParamDto = new ProcessInstanceParamDto();
            processInstanceParamDto.setProcessInstanceIdList(processInstanceIdList);
            return bean.exportBatch(processInstanceParamDto);


        }

        while (true) {

            PageResultDto<Map<String, Object>> pageResultDto = ReportStrategyFactory.queryDataList(param, process,
                    page, PAGE_MAX_COUNT).getData();
            List<Map<String, Object>> dataList = pageResultDto.getRecords();

            if(CollUtil.isEmpty(dataList)){
                break;
            }


            int index = 1;
            for (Map<String, Object> map : dataList) {

                String userId = MapUtil.getStr(map,"userId");
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

                Integer status = MapUtil.getInt(map,"status");
                Integer result = MapUtil.getInt(map,"result");

                //每个数据长度数组
                List<Integer> lengthList = new ArrayList<>();


                for (FormItemVO formItemVO : formItemVOList) {
                    Object value = map.get(formItemVO.getId());
                    String s = value == null ? null : JsonUtil.toJSONString(value);
                    //dict.set(formItemVO.getName(), value);

                    int length = FormStrategyFactory.length(s, formItemVO.getType());
                    if (length > 1) {
                        lengthList.add(length);
                    }
                }

                int minV = 1;

                for (int i = 0; i < lengthList.size(); i++) {
                    minV = NumberUtil.multiple(lengthList.get(i), minV);

                }
                int indexNo = (page - 1) * PAGE_MAX_COUNT + index;
                indexLengthMap.put(indexNo, minV);
                log.info("最小公倍数:{}", minV);

                //找到每个索引起始位置
                int startIndex = 0;
                for (int i = 1; i < indexNo; i++) {
                    startIndex += indexLengthMap.get(i);
                }
                log.info("序号:{} 起始索引位置{}", indexNo, startIndex);


                //前三列
                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(0);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(0, mergeMap);
                }

                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(1);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(1, mergeMap);
                }

                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(2);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(2, mergeMap);
                }

                String createTime = MapUtil.getStr(map, "createTime");

                for (int i = 0; i < minV; i++) {
                    Dict dict = Dict.create();
                    dict.set("序号", indexNo);
                    dict.set("发起人", user.getName());
                    dict.set("发起时间", createTime);
                    dict.set("状态", IBaseEnum.getLabelByValue(status, ProcessInstanceRecordStatusEnum.class));
                    dict.set("审批结果", result == null ? "" :
                            IBaseEnum.getLabelByValue(result, ApproveResultEnum.class));


                    int tempIndex = 5;

                    for (FormItemVO formItemVO : formItemVOList) {

                        Map<Integer, Integer> mergeMap = mergeMapList.get(tempIndex);
                        if (mergeMap == null) {
                            mergeMap = new HashMap<>();
                        }


                        Object value = map.get(formItemVO.getId());
                        String s = value == null ? null : JsonUtil.toJSONString(value);
                        dict.set(formItemVO.getName(), "");


                        int length = FormStrategyFactory.length(s, formItemVO.getType());
                        if (length > 1) {
                            //计算出每条数据占用的行数
                            int i1 = minV / length;
                            //计算出当前应该是第几条数据
                            int i2 = (i) / i1;
                            String excelShow = FormStrategyFactory.getStrategy(formItemVO.getType()).getExcelDataShow(s, i2);
                            if (formItemVO.getType().equals(FormTypeEnum.UPLOAD_IMAGE.getValue())) {
                                int tempF = tempIndex;
                                int startIndexF = startIndex + 1 + i2 * i1;
                                //签名是图片
                                long c = excelPicVoList.stream().filter(w -> w.getCol() == tempF && w.getRow() == (startIndexF)).count();
                                if (c == 0) {
                                    ExcelPicVo excelPicVo = new ExcelPicVo();
                                    excelPicVo.setRow(startIndexF);
                                    excelPicVo.setCol(tempIndex);
                                    excelPicVo.setUrl(excelShow);
                                    excelPicVoList.add(excelPicVo);
                                }
                                // dict.set(formItemVO.getName(), excelShow);

                            } else {
                                dict.set(formItemVO.getName(), excelShow);
                            }


                            mergeMap.put(startIndex + 1 + i2 * i1, startIndex + 1 + i2 * i1 + i1 - 1);


                        } else {
                            if (StrUtil.isNotBlank(s)) {
                                String excelShow =
                                        FormStrategyFactory.getStrategy(formItemVO.getType()).getExcelDataShow(s, 0);

                                int tempF = tempIndex;
                                int startIndexF = startIndex + 1;

                                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getValue(), FormTypeEnum.SIGNATURE.getValue())) {

                                    //签名是图片
                                    long c = excelPicVoList.stream().filter(w -> w.getCol() == tempF && w.getRow() == (startIndexF)).count();
                                    if (c == 0) {
                                        ExcelPicVo excelPicVo = new ExcelPicVo();
                                        excelPicVo.setRow(startIndex + 1);
                                        excelPicVo.setCol(tempIndex);
                                        excelPicVo.setUrl(excelShow);
                                        excelPicVoList.add(excelPicVo);
                                    }
                                    //dict.set(formItemVO.getName(), excelShow);

                                } else {
                                    dict.set(formItemVO.getName(), excelShow);
                                }
                            }

                            mergeMap.put(startIndex + 1, startIndex + minV);
                        }
                        mergeMapList.put(tempIndex, mergeMap);

                        tempIndex++;

                    }
                    records.add(dict);

                }

                index++;

            }

            page++;

        }

        String format = StrUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());
        ExcelWriter writer = new ExcelWriter(format, "表1");


        for (Map.Entry<Integer, Map<Integer, Integer>> integerMapEntry : mergeMapList.entrySet()) {
            Integer key = integerMapEntry.getKey();
            Map<Integer, Integer> value = integerMapEntry.getValue();
            for (Map.Entry<Integer, Integer> integerIntegerEntry : value.entrySet()) {
                if (integerIntegerEntry.getKey().intValue() < integerIntegerEntry.getValue()) {
                    writer.merge(integerIntegerEntry.getKey(), integerIntegerEntry.getValue(), key, key, "", false);

                }

            }


        }

        for (ExcelPicVo excelPicVo : excelPicVoList) {
            File file = new File(StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(excelPicVo.getUrl())));
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            HttpUtil.download(excelPicVo.getUrl(), fileOutputStream, true);
            writer.writeImg(file, excelPicVo.getCol(), excelPicVo.getRow(), excelPicVo.getCol() + 1, excelPicVo.getRow() + 1);
        }


        writer.write(records, true);
        writer.close();


        R<String> r = fileService.save(FileUtil.readBytes(format), StrUtil.format("{}-报表.xls", process.getName()));

        return r;

    }


}
