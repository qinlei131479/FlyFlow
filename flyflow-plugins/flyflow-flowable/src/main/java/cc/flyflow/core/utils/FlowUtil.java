package cc.flyflow.core.utils;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Date;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.RedisKeyClass.DEFAULT_BIZ_CODE;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/9/20 23:05
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FlowUtil {

    private static String buildDefaultFlowCode() {
        StringRedisTemplate redisTemplate = SpringUtil.getBean(StringRedisTemplate.class);

        //按小时增长
        String redisKey = CharSequenceUtil.format(DEFAULT_BIZ_CODE, DateUtil.format(new Date(), "yyyyMMddHH"));

        Long increment = redisTemplate.opsForValue().increment(redisKey);

        try {
            return CharSequenceUtil.format("F{}{}", DateUtil.format(new Date(), "yyyyMMddHHmm"), StrUtil.fillBefore(String.valueOf(increment), '0', 5));
        } finally {
            redisTemplate.expire(redisKey, Duration.ofDays(1));
        }
    }

    public static String buildFlowCode(FlowSettingDto.CustomRule customRule) {
        if (customRule == null || !customRule.getEnable()) {
            return buildDefaultFlowCode();
        }

        StringRedisTemplate redisTemplate = SpringUtil.getBean(StringRedisTemplate.class);

        String prefix = customRule.getPrefix();
        Integer middle = customRule.getMiddle();
        Integer serino = customRule.getSerino();

        String middleS = "";
        if (middle == 2) {
            middleS = "-";
        }
        if (middle == 3) {
            middleS = "|";
        }
        if (middle == 4) {
            middleS = DateUtil.format(new Date(), "yyyyMMdd");
        }

        String redisKey = CharSequenceUtil.format(FlyFlowConstant.RedisKeyClass.BIZ_CODE, prefix, middleS);
        Long increment = redisTemplate.opsForValue().increment(redisKey);
        assert increment != null;

        String processInstanceBizCode = CharSequenceUtil.format("{}{}{}", prefix, middleS, StrUtil.fillBefore(String.valueOf(increment), '0', serino));

        if (middle == 4 && increment <= 1) {
            //设置过期时间
            redisTemplate.expire(redisKey, Duration.ofDays(1));
        }
        return processInstanceBizCode;
    }

}
