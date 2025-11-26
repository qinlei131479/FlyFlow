package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IFormService;
import cc.flyflow.biz.vo.FormRecognizeImgParamVo;
import cc.flyflow.biz.vo.FormRemoteSelectOptionParamVo;
import cc.flyflow.biz.vo.QueryFormListParamVo;
import cc.flyflow.biz.vo.form.DynamicFormListParamVo;
import cc.flyflow.inner.api.annos.WebRequestDecrypt;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 表单相关控制器
 */

@Tag(name = "表单相关控制器", description = "表单相关控制器")
@RestController
@RequestMapping(value = "form")
public class FormController {
    @Resource
    private IFormService formService;

    /**
     * 获取下拉选项
     *
     * @return
     */


    @Operation(summary = "获取下拉选项", description = "获取下拉选项")
    @PostMapping("selectOptions")
    public R<Object> selectOptions(@RequestBody FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo) {

        return formService.selectOptions(formRemoteSelectOptionParamVo);
    }

    /**
     * 图片识别处理
     * @param formRecognizeImgParamVo
     * @return  表单识别值
     */
    @WebResponseEncrypt
    @WebRequestDecrypt
    @PostMapping("recognizeImg")
    public R<Map<String,Object>> recognizeImg(@Validated @RequestBody FormRecognizeImgParamVo formRecognizeImgParamVo) {

        return formService.recognizeImg(formRecognizeImgParamVo);
    }


    @Operation(summary = "获取级联下拉选项", description = "获取级联下拉选项")
    @PostMapping("selectCascadeOptions")
    public R<Object> selectCascadeOptions(@RequestBody FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo) {

        return formService.selectCascadeOptions(formRemoteSelectOptionParamVo);
    }

    /**
     * 获取表单数据
     *
     * @param taskDto 参数
     * @return
     */


    @Operation(summary = "获取表单数据", description = "获取表单数据")
    @PostMapping("getFormList")
    public R<List<FormItemVO>> getFormList(@RequestBody QueryFormListParamVo taskDto) {
        return formService.getFormList(taskDto);
    }

    /**
     * 获取表单详细数据
     *
     * @param taskDto 参数
     * @return
     */


    @Operation(summary = "获取表单详细数据", description = "获取表单详细数据")
    @PostMapping("getFormDetail")
    @WebResponseEncrypt
    public R<Object> getFormDetail(@RequestBody QueryFormListParamVo taskDto) {
        return formService.getFormDetail(taskDto);
    }

    /**
     * 动态表单
     *
     * @param dynamicFormListParamVo
     * @return
     */


    @Operation(summary = "动态表单", description = "动态表单")
    @PostMapping("dynamicFormList")
    public R<Map<String, Object>> dynamicFormList(@RequestBody DynamicFormListParamVo dynamicFormListParamVo) {
        return formService.dynamicFormList(dynamicFormListParamVo);
    }
}
