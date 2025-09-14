package cc.flyflow.web.controller;

import cc.flyflow.common.config.NotWriteLogAnno;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.sync.api.third.NotifyApi;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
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
    public void notifyMsg(String msg_signature, String timestamp, String nonce,
                          String echostr, HttpServletResponse response, HttpServletRequest request) {

        R r = notifyApi.receive(msg_signature, timestamp, nonce, echostr, request.getInputStream());


        if (StrUtil.isNotBlank(echostr)) {
            if(r.isOk()){
                response.getWriter().println(r.getData());
                return;
            }
            response.getWriter().println("非法请求");
            return;

        }


//        //部门新增了
//        if (StrUtil.equals(changeType, "create_party")) {
//            deptService.newAddDeptEvent(inMessage.getId(), inMessage.getParentId());
//        }
//        //部门删除了
//        if (StrUtil.equals(changeType, "delete_party")) {
//            deptService.delDeptEvent(inMessage.getId());
//        }
//        //用户修改了
//        if (StrUtil.equals(changeType, "update_user")) {
//            userService.updateUserNotify(inMessage.getUserId());
//        }
//
//        //用户删除了
//        if (StrUtil.equals(changeType, "delete_user")) {
//            userService.delUserNotify(CollUtil.newArrayList(inMessage.getUserId()));
//        }
//
//        //用户新增了
//        if (StrUtil.equals(changeType, "create_user")) {
//            userService.newAddUserNotify(CollUtil.newArrayList(inMessage.getUserId()));
//        }
//        //修改标签了--角色
//        if (StrUtil.equals(changeType, "update_tag")) {
//            String addUserItems = inMessage.getAddUserItems();
//            String delUserItems = inMessage.getDelUserItems();
//
//            String tagId = inMessage.getTagId();
//            if (StrUtil.isNotBlank(addUserItems)) {
//                //新增
//                roleUserService.addRole(addUserItems, tagId);
//            }
//            if (StrUtil.isNotBlank(delUserItems)) {
//                //删除
//                roleUserService.delRole(delUserItems, tagId);
//            }
//        }


    }

}
