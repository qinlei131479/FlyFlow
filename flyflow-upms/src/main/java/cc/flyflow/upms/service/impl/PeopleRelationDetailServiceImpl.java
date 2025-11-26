package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.IBaseEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.constants.PeopleRelationDetailBizTypeEnum;
import cc.flyflow.outer.api.dto.CreatePeopleRelationDetailDto;
import cc.flyflow.outer.api.dto.EditPeopleRelationDetailDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.upms.entity.PeopleRelationDetail;
import cc.flyflow.upms.entity.PeopleRelationMain;
import cc.flyflow.upms.mapper.PeopleRelationDetailMapper;
import cc.flyflow.upms.service.IPeopleRelationDetailService;
import cc.flyflow.upms.service.IPeopleRelationMainService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/28 9:55
 */
@Service
@Slf4j
public class PeopleRelationDetailServiceImpl extends ServiceImpl<PeopleRelationDetailMapper, PeopleRelationDetail> implements IPeopleRelationDetailService, ITenantClearService<PeopleRelationDetail> {

    @Resource
    private IPeopleRelationMainService mainService;

    /**
     * 保存人员关系
     *
     * @param createPeopleRelationDetailDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> add(CreatePeopleRelationDetailDto createPeopleRelationDetailDto) {

        String bizCode = createPeopleRelationDetailDto.getBizCode();
        List<NodeUser> handleUserList = createPeopleRelationDetailDto.getHandleUserList();
        List<NodeUser> joinUserList = createPeopleRelationDetailDto.getJoinUserList();

        String code = IdUtil.fastSimpleUUID();


        PeopleRelationMain peopleRelationMain = new PeopleRelationMain();
        peopleRelationMain.setHandleTitle(CharSequenceUtil.format("用户：{}等{}人", handleUserList.get(0).getName(), handleUserList.size()));
        NodeUser firstUser = joinUserList.get(0);
        String type = firstUser.getType();
        peopleRelationMain.setJoinTitle(CharSequenceUtil.format("{}：{}等{}人/部门",
                IBaseEnum.getLabelByValue(type, NodeUserTypeEnum.class),
                firstUser.getName(), joinUserList.size()));
        peopleRelationMain.setCode(code);
        peopleRelationMain.setBizCode(bizCode);


        mainService.save(peopleRelationMain);

        //保存关联关系
        for (NodeUser nodeUser : handleUserList) {
            PeopleRelationDetail entity = new PeopleRelationDetail();
            entity.setTypeId(nodeUser.getId());
            entity.setType(nodeUser.getType());
            entity.setContainChildrenDept(nodeUser.getContainChildrenDept());
            entity.setBizType(PeopleRelationDetailBizTypeEnum.HANDLE.getValue());
            entity.setMainCode(code);
            entity.setBizCode(bizCode);


            this.save(entity);
        }
        for (NodeUser nodeUser : joinUserList) {
            PeopleRelationDetail entity = new PeopleRelationDetail();
            entity.setTypeId(nodeUser.getId());
            entity.setType(nodeUser.getType());
            entity.setContainChildrenDept(nodeUser.getContainChildrenDept());
            entity.setBizType(PeopleRelationDetailBizTypeEnum.JOIN.getValue());
            entity.setMainCode(code);
            entity.setBizCode(bizCode);


            this.save(entity);
        }
        return R.success();
    }

    /**
     * 修改人员关系
     *
     * @param editPeopleRelationDetailParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> edit(EditPeopleRelationDetailDto editPeopleRelationDetailParamDto) {
        String bizCode = editPeopleRelationDetailParamDto.getBizCode();

        String mainCode = editPeopleRelationDetailParamDto.getMainCode();


        Long count = mainService
                .count(QueryWrapper.create().eq(PeopleRelationMain::getBizCode, bizCode)
                        .eq(PeopleRelationMain::getCode, mainCode));
        if (count <= 0) {
            return R.fail("主业务数据不存在,请刷新页面重试");
        }


        //先删除
        this

                .remove(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode)
                        .eq(PeopleRelationDetail::getMainCode, mainCode));

        mainService

                .remove(QueryWrapper.create().eq(PeopleRelationMain::getBizCode, bizCode)
                        .eq(PeopleRelationMain::getCode, mainCode));

        //再准备插入

        List<NodeUser> handleUserList = editPeopleRelationDetailParamDto.getHandleUserList();
        List<NodeUser> joinUserList = editPeopleRelationDetailParamDto.getJoinUserList();


        PeopleRelationMain peopleRelationMain = new PeopleRelationMain();
        peopleRelationMain.setHandleTitle(CharSequenceUtil.format("用户：{}等{}人", handleUserList.get(0).getName(), handleUserList.size()));
        NodeUser firstUser = joinUserList.get(0);
        String type = firstUser.getType();
        peopleRelationMain.setJoinTitle(CharSequenceUtil.format("{}：{}等{}人/部门",
                IBaseEnum.getLabelByValue(type, NodeUserTypeEnum.class),
                firstUser.getName(), joinUserList.size()));
        peopleRelationMain.setCode(mainCode);
        peopleRelationMain.setBizCode(bizCode);


        mainService.save(peopleRelationMain);

        //保存关联关系
        for (NodeUser nodeUser : handleUserList) {
            PeopleRelationDetail entity = new PeopleRelationDetail();
            entity.setTypeId(nodeUser.getId());
            entity.setType(nodeUser.getType());
            entity.setContainChildrenDept(nodeUser.getContainChildrenDept());
            entity.setBizType(PeopleRelationDetailBizTypeEnum.HANDLE.getValue());
            entity.setMainCode(mainCode);
            entity.setBizCode(bizCode);


            this.save(entity);
        }
        for (NodeUser nodeUser : joinUserList) {
            PeopleRelationDetail entity = new PeopleRelationDetail();
            entity.setTypeId(nodeUser.getId());
            entity.setType(nodeUser.getType());
            entity.setContainChildrenDept(nodeUser.getContainChildrenDept());
            entity.setBizType(PeopleRelationDetailBizTypeEnum.JOIN.getValue());
            entity.setMainCode(mainCode);
            entity.setBizCode(bizCode);


            this.save(entity);
        }
        return R.success();
    }

    /**
     * 查询详细数据
     *
     * @param bizCode
     * @param mainCode
     * @return
     */
    @Override
    public R<CreatePeopleRelationDetailDto> queryDetail(String bizCode, String mainCode) {

        List<PeopleRelationDetail> list = this

                .list(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode)
                        .eq(PeopleRelationDetail::getMainCode, mainCode));

        if (CollUtil.isEmpty(list)) {
            return R.fail("数据不存在");
        }
        Map<String, UserDto> userDtoMap = new HashMap<>();
        Map<String, DeptDto> deptDtoMap = new HashMap<>();


        //所有用户信息
        Set<String> userIdSet = list.stream().filter(w -> CharSequenceUtil.equals(w.getType(),
                NodeUserTypeEnum.USER.getValue())).map(PeopleRelationDetail::getTypeId).collect(Collectors.toSet());

        if (CollUtil.isNotEmpty(userIdSet)) {
            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet, null);
            userDtoMap.putAll(stringUserDtoMap);
        }
        //所有部门信息
        List<String> deptIdList = list.stream().filter(w -> CharSequenceUtil.equals(w.getType(),
                NodeUserTypeEnum.DEPT.getValue())).map(PeopleRelationDetail::getTypeId).toList();

        if (CollUtil.isNotEmpty(deptIdList)) {
            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
            deptDtoMap.putAll(deptList.stream().collect(Collectors.toMap(DeptDto::getId, w -> w)));
        }

        CreatePeopleRelationDetailDto dto = new CreatePeopleRelationDetailDto();

        List<PeopleRelationDetail> handleDetailList = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.HANDLE.getValue())).toList();

        List<NodeUser> handleUserList = new ArrayList<>();

        for (PeopleRelationDetail peopleRelationDetail : handleDetailList) {
            String name = CharSequenceUtil.equals(peopleRelationDetail.getType(), NodeUserTypeEnum.USER.getValue()) ?
                    userDtoMap.get(peopleRelationDetail.getTypeId()).getName() :
                    deptDtoMap.get(peopleRelationDetail.getTypeId()).getName();

            String avatar = CharSequenceUtil.equals(peopleRelationDetail.getType(), NodeUserTypeEnum.USER.getValue()) ?
                    userDtoMap.get(peopleRelationDetail.getTypeId()).getAvatarUrl() :
                    null;
            NodeUser nodeUser =
                    NodeUser.builder().id(peopleRelationDetail.getTypeId()).type(peopleRelationDetail.getType())
                            .name(name)
                            .avatar(avatar)
                            .selected(true).build();
            handleUserList.add(nodeUser);
        }
        dto.setHandleUserList(handleUserList);


        List<PeopleRelationDetail> joinDetailList = list.stream().filter(w -> CharSequenceUtil.equals(w.getBizType(),
                PeopleRelationDetailBizTypeEnum.JOIN.getValue())).toList();

        List<NodeUser> joinUserList = new ArrayList<>();

        for (PeopleRelationDetail peopleRelationDetail : joinDetailList) {
            String name = CharSequenceUtil.equals(peopleRelationDetail.getType(), NodeUserTypeEnum.USER.getValue()) ?
                    userDtoMap.get(peopleRelationDetail.getTypeId()).getName() :
                    deptDtoMap.get(peopleRelationDetail.getTypeId()).getName();
            String avatar = CharSequenceUtil.equals(peopleRelationDetail.getType(), NodeUserTypeEnum.USER.getValue()) ?
                    userDtoMap.get(peopleRelationDetail.getTypeId()).getAvatarUrl() :
                    null;
            NodeUser nodeUser =
                    NodeUser.builder().id(peopleRelationDetail.getTypeId()).type(peopleRelationDetail.getType())
                            .name(name)
                            .avatar(avatar)
                            .selected(true).build();
            joinUserList.add(nodeUser);
        }
        dto.setJoinUserList(joinUserList);


        dto.setBizCode(bizCode);


        return R.success(dto);
    }

    /**
     * 删除人员关系
     *
     * @param bizCode
     * @param mainCodeList
     * @return
     */
    @Transactional
    @Override
    public R<Object> delete(String bizCode, List<String> mainCodeList) {
        this
                .remove(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode)
                        .in(PeopleRelationDetail::getMainCode, mainCodeList));
        mainService
                .remove(QueryWrapper.create().eq(PeopleRelationMain::getBizCode, bizCode)
                        .in(PeopleRelationMain::getCode, mainCodeList));
        return R.success();
    }


}
