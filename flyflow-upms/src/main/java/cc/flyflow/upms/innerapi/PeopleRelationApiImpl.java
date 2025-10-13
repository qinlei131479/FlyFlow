package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.PeopleRelationApi;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.constants.PeopleRelationDetailBizTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cc.flyflow.outer.api.dto.third.UserQueryDto;
import cc.flyflow.upms.entity.PeopleRelationDetail;
import cc.flyflow.upms.service.IPeopleRelationDetailService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: PeopleRelationApiImpl
 * @author: zhj
 * @date: 2025/9/28 22:34
 * @Version: 1.0
 * @description:
 */
@Component
@RequiredArgsConstructor
public class PeopleRelationApiImpl implements PeopleRelationApi {

    private final IPeopleRelationDetailService peopleRelationDetailService;

    /**
     * 查询业务关联表的经办人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    @Override
    public R<List<String>> queryPeopleRelationBizHandleUserIdList(String bizCode, List<String> userIdList) {
        List<PeopleRelationDetail> list = peopleRelationDetailService.list(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode));
        if (list.isEmpty()) {
            return R.success(new ArrayList<>());
        }
        //查询部门id
        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(userIdList), null);
        Set<String> deptIdSet = new LinkedHashSet<>();
        for (Map.Entry<String, UserDto> entry : userDtoMap.entrySet()) {
            deptIdSet.addAll(entry.getValue().getDeptIdList());
        }
        //查询匹配的数据
        List<String> mainCodeList = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> ((CharSequenceUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()) && CollUtil.contains(userIdList, w.getTypeId())) || (
                        CharSequenceUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getValue()) && CollUtil.contains(deptIdSet,
                                w.getTypeId())
                ))).map(PeopleRelationDetail::getMainCode).collect(Collectors.toList());

        Set<String> userIdSet = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.HANDLE.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode())).map(PeopleRelationDetail::getTypeId).collect(Collectors.toSet());

        return R.success(CollUtil.newArrayList(userIdSet));
    }

    /**
     * 查询业务关联的参与人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    @Override
    public R<List<String>> queryPeopleRelationBizJoinUserIdList(String bizCode, List<String> userIdList) {
        List<PeopleRelationDetail> list = peopleRelationDetailService.list(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode));
        if (list.isEmpty()) {
            return R.success(new ArrayList<>());
        }

        //查询匹配的数据
        List<String> mainCodeList = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.HANDLE.getValue()))
                .filter(w -> CharSequenceUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()) && CollUtil.contains(userIdList, w.getTypeId())
                ).map(PeopleRelationDetail::getMainCode).collect(Collectors.toList());

        Set<String> userIdSet = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode()))
                .filter(w -> CharSequenceUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()))
                .map(PeopleRelationDetail::getTypeId)
                .collect(Collectors.toSet());
        Set<String> deptIdSet = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode()))
                .filter(w -> CharSequenceUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getValue()))
                .map(PeopleRelationDetail::getTypeId)
                .collect(Collectors.toSet());

        if (CollUtil.isNotEmpty(deptIdSet)) {
            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(UserQueryDto.builder().deptIdList(CollUtil.newArrayList(deptIdSet)).build());
            userIdSet.addAll(userPropertyDtos.stream().map(UserPropertyDto::getUserId).collect(Collectors.toSet()));
        }

        return R.success(CollUtil.newArrayList(userIdSet));
    }
}
