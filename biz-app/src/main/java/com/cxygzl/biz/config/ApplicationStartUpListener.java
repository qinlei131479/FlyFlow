package com.cxygzl.biz.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.ProcessForm;
import com.cxygzl.biz.service.IProcessFormService;
import com.cxygzl.biz.service.IProcessService;
import com.cxygzl.biz.utils.DbUtil;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

import static com.cxygzl.common.constants.ProcessInstanceConstant.PAGE_MAX_COUNT;

/**
 * 应用启动完成
 */
@Component
@Slf4j
public class ApplicationStartUpListener implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private IProcessFormService processFormService;
    @Resource
    private IProcessService processService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("应用启动完成");

        Long count = processFormService.lambdaQuery().count();
        if(count==0){

            int page=1;


            while (true){
                List<Process> processList = processService.lambdaQuery().page(new Page<>(page, PAGE_MAX_COUNT)).getRecords();
                if(processList.isEmpty()){
                    break;
                }

                for (Process process : processList) {


                    String formItems = process.getFormItems();
                    List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);

                    for (FormItemVO formItemVO : formItemVOS) {


                        ProcessForm processForm = new ProcessForm();
                        processForm.setUniqueId(process.getUniqueId());
                        processForm.setFlowId(process.getFlowId());
                        processForm.setFormName(formItemVO.getName());
                        processForm.setFormId(formItemVO.getId());
                        processForm.setFormType(formItemVO.getType());
                        processForm.setProps(JsonUtil.toJSONString(formItemVO.getProps()));
                        processForm.setTenantId(process.getTenantId());
                        processFormService.save(processForm);
                    }

                    DbUtil.addColumn(formItemVOS,process.getUniqueId(),process.getName());


                }

                page++;
            }
        }
    }



}
