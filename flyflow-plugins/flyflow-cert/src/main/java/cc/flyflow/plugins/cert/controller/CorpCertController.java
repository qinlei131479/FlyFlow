package cc.flyflow.plugins.cert.controller;

import cc.flyflow.plugins.cert.dto.request.CreateCorpCertParamVo;
import cc.flyflow.plugins.cert.dto.request.GenerateCorpCertSealUrlParamVo;
import cc.flyflow.plugins.cert.dto.response.QueryAllCorpCertVo;
import cc.flyflow.plugins.cert.service.ICorpCertService;
import cc.flyflow.outer.api.dto.R;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业签章接口
 */

@Tag(name = "签署接口", description = "签署接口")
@RestController
@RequestMapping(value = "corpCert")
public class CorpCertController {

    @Resource
    private ICorpCertService corpCertService;


    /**
     * 新增签章
     *
     * @param createCorpCertParamVo
     * @return
     */
    @PostMapping("create")
    public R<Object> create(@RequestBody CreateCorpCertParamVo createCorpCertParamVo) {
        return corpCertService.create(createCorpCertParamVo);
    }

    /**
     * 生成印章图片url
     *
     * @param generateCorpCertSealUrlParamVo
     * @return
     */
    @PostMapping("generateSealUrl")
    public R<String> generateSealUrl(@RequestBody GenerateCorpCertSealUrlParamVo generateCorpCertSealUrlParamVo) {
        return corpCertService.generateSealUrl(generateCorpCertSealUrlParamVo);
    }


    /**
     * 获取所有的印章
     *
     * @return
     */
    @GetMapping("queryAllCorpCert")
    public R<List<QueryAllCorpCertVo>> queryAllCorpCert() {
        return corpCertService.queryAllCorpCert();
    }
}
