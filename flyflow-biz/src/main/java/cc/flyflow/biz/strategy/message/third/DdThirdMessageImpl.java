package cc.flyflow.biz.strategy.message.third;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.biz.strategy.message.ThirdMessageStrategy;
import cc.flyflow.outer.api.constants.YesNoEnum;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiGettokenRequest;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.dingtalk.api.request.OapiV2UserGetbymobileRequest;
import com.dingtalk.api.response.OapiGettokenResponse;
import com.dingtalk.api.response.OapiMessageCorpconversationAsyncsendV2Response;
import com.dingtalk.api.response.OapiV2UserGetbymobileResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/26 9:46
 */
@Slf4j
@Component
@ConditionalOnExpression("#{environment['dd.config.agent-id']!=null}")
public class DdThirdMessageImpl implements ThirdMessageStrategy, InitializingBean {


    @Value("${dd.config.agent-id}")
    private Long agentId;
    @Value("${dd.config.app-key}")
    private String appKey;
    @Value("${dd.config.app-secret}")
    private String appSecret;

    @Resource
    private RedisTemplate redisTemplate;

    @SneakyThrows
    private String getUserIdByPhone(String phone) {
        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/getbymobile");
        OapiV2UserGetbymobileRequest req = new OapiV2UserGetbymobileRequest();
        req.setMobile(phone);
        OapiV2UserGetbymobileResponse rsp = client.execute(req, getAccessToken());
        OapiV2UserGetbymobileResponse.UserGetByMobileResponse result = rsp.getResult();
        log.info("根据手机号：{} 查询钉钉的用户id返回值：{}", phone, JsonUtil.toJSONString(rsp));
        if (rsp.getErrcode() == 0) {
            return result.getUserid();
        }
        return null;
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @SneakyThrows
    @Override
    public void sendMessage(MessageDto messageDto) {

        String userId = messageDto.getUserId();
        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());
        if (user == null || Convert.toInt(user.getDdAccount(), YesNoEnum.NO.getValue()) == YesNoEnum.NO.getValue().intValue()) {
            return;
        }
        String phone = user.getPhone();
        String userIdByPhone = getUserIdByPhone(phone);
        if (StrUtil.isBlank(userIdByPhone)) {
            return;
        }


        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2");
        OapiMessageCorpconversationAsyncsendV2Request request = new OapiMessageCorpconversationAsyncsendV2Request();
        request.setAgentId(agentId);
        request.setUseridList(userIdByPhone);
        request.setToAllUser(false);

        OapiMessageCorpconversationAsyncsendV2Request.Msg msg = new OapiMessageCorpconversationAsyncsendV2Request.Msg();


        //oa消息
        msg.setMsgtype("oa");
        OapiMessageCorpconversationAsyncsendV2Request.OA oa = new OapiMessageCorpconversationAsyncsendV2Request.OA();


        OapiMessageCorpconversationAsyncsendV2Request.Head head = new OapiMessageCorpconversationAsyncsendV2Request.Head();
        head.setBgcolor("FFBBBBBB");
        head.setText(messageDto.getTitle());
        oa.setHead(head);

        OapiMessageCorpconversationAsyncsendV2Request.Body body = new OapiMessageCorpconversationAsyncsendV2Request.Body();
        body.setAuthor(messageDto.getStartUserName());
        body.setContent(messageDto.getContent());
//        body.setFileCount();
        ArrayList<OapiMessageCorpconversationAsyncsendV2Request.Form> formArrayList = new ArrayList<>();
        {
            OapiMessageCorpconversationAsyncsendV2Request.Form e = new OapiMessageCorpconversationAsyncsendV2Request.Form();
            e.setKey("分组");
            e.setValue(messageDto.getGroupName());


            formArrayList.add(e);
        }
        {
            OapiMessageCorpconversationAsyncsendV2Request.Form e = new OapiMessageCorpconversationAsyncsendV2Request.Form();
            e.setKey("流程");
            e.setValue(messageDto.getFlowName());


            formArrayList.add(e);
        }

        body.setForm(formArrayList);
//        body.setImage();
//        body.setRich();
        body.setTitle(messageDto.getTitle());

        oa.setBody(body);

        msg.setOa(oa);

        request.setMsg(msg);

        log.info("发送钉钉消息参数：{}", JsonUtil.toJSONString(request));

        OapiMessageCorpconversationAsyncsendV2Response rsp = client.execute(request, getAccessToken());
        log.info("发送钉钉消息返回：{}", JsonUtil.toJSONString(rsp));
    }

    /**
     * 获取令牌
     *
     * @return
     */
    @SneakyThrows
    private String getAccessToken() {

        ValueOperations valueOperations = redisTemplate.opsForValue();
        Object o = valueOperations.get("dingtalk_access_token");
        if (o != null) {
            return o.toString();
        }

        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/gettoken");
        OapiGettokenRequest request = new OapiGettokenRequest();
        request.setAppkey(appKey);
        request.setAppsecret(appSecret);
        request.setHttpMethod("GET");
        OapiGettokenResponse response = client.execute(request);
        String accessToken = response.getAccessToken();
        valueOperations.set("dingtalk_access_token", accessToken, response.getExpiresIn() - 600, TimeUnit.SECONDS);
        return accessToken;

    }

    /**
     * Invoked by the containing {@code BeanFactory} after it has set all bean properties
     * and satisfied {@link BeanFactoryAware}, {@code ApplicationContextAware} etc.
     * <p>This method allows the bean instance to perform validation of its overall
     * configuration and final initialization when all bean properties have been set.
     *
     * @throws Exception in the event of misconfiguration (such as failure to set an
     *                   essential property) or if initialization fails for any other reason
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("ddThirdMessage");
    }
}
