package cc.flyflow.upms.controller;

import cc.flyflow.inner.api.config.log.NotWriteLogAnno;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.sync.api.third.NotifyApi;
import cn.hutool.core.text.CharSequenceUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/8/7 10:04
 */
@RestController
@RequestMapping("qw")
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.QW)
public class QwController {

    @Resource
    private NotifyApi notifyApi;

    /**
     * 企微通知接口
     *
     * @return
     */
    @RequestMapping("notify")
    @SneakyThrows
    @NotWriteLogAnno(printResultLog = false, paramsExclude = {"response", "request"})
    public void notifyMsg(@RequestParam("msg_signature") String msgSignature, String timestamp, String nonce,
                          String echostr, HttpServletResponse response, HttpServletRequest request) {

        R<Object> r = notifyApi.receive(msgSignature, timestamp, nonce, echostr, request.getInputStream());


        if (CharSequenceUtil.isNotBlank(echostr)) {
            if (r.isOk()) {
                response.getWriter().println(r.getData());
                return;
            }
            response.getWriter().println("非法请求");


        }


    }

}
