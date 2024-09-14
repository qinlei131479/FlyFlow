package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.PeopleRelationDetail;
import cc.flyflow.biz.entity.PeopleRelationMain;
import cc.flyflow.biz.mapper.PeopleRelationDetailMapper;
import cc.flyflow.biz.service.IPeopleRelationDetailService;
import cc.flyflow.biz.service.IPeopleRelationMainService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.constants.IBaseEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.PeopleRelationDetailBizTypeEnum;
import cc.flyflow.common.dto.CreatePeopleRelationDetailDto;
import cc.flyflow.common.dto.EditPeopleRelationDetailDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/28 9:55
 */
@Service
@Slf4j
public class PeopleRelationDetailServiceImpl extends ServiceImpl<PeopleRelationDetailMapper, PeopleRelationDetail> implements IPeopleRelationDetailService, ITenantClearService {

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
    public R add(CreatePeopleRelationDetailDto createPeopleRelationDetailDto) {

        String bizCode = createPeopleRelationDetailDto.getBizCode();
        List<NodeUser> handleUserList = createPeopleRelationDetailDto.getHandleUserList();
        List<NodeUser> joinUserList = createPeopleRelationDetailDto.getJoinUserList();

        String code = IdUtil.fastSimpleUUID();

        {


            PeopleRelationMain entity = new PeopleRelationMain();
            entity.setHandleTitle(StrUtil.format("用户：{}等{}人", handleUserList.get(0).getName(), handleUserList.size()));
            NodeUser nodeUser = joinUserList.get(0);
            String type = nodeUser.getType();
            entity.setJoinTitle(StrUtil.format("{}：{}等{}人/部门",
                    IBaseEnum.getLabelByValue(type, NodeUserTypeEnum.class),
                    nodeUser.getName(), joinUserList.size()));
            entity.setCode(code);
            entity.setBizCode(bizCode);


            mainService.save(entity);
        }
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
    public R edit(EditPeopleRelationDetailDto editPeopleRelationDetailParamDto) {
        String bizCode = editPeopleRelationDetailParamDto.getBizCode();

        String mainCode = editPeopleRelationDetailParamDto.getMainCode();

        {
            Long count = mainService.lambdaQuery().eq(PeopleRelationMain::getBizCode, bizCode)
                    .eq(PeopleRelationMain::getCode, mainCode)
                    .count();
            if (count <= 0) {
                return R.fail("主业务数据不存在,请刷新页面重试");
            }
        }

        //先删除
        this.lambdaUpdate()
                .eq(PeopleRelationDetail::getBizCode, bizCode)
                .eq(PeopleRelationDetail::getMainCode, mainCode)
                .remove();

        mainService.lambdaUpdate()
                .eq(PeopleRelationMain::getBizCode, bizCode)
                .eq(PeopleRelationMain::getCode, mainCode)
                .remove();

        //再准备插入

        List<NodeUser> handleUserList = editPeopleRelationDetailParamDto.getHandleUserList();
        List<NodeUser> joinUserList = editPeopleRelationDetailParamDto.getJoinUserList();


        {


            PeopleRelationMain entity = new PeopleRelationMain();
            entity.setHandleTitle(StrUtil.format("用户：{}等{}人", handleUserList.get(0).getName(), handleUserList.size()));
            NodeUser nodeUser = joinUserList.get(0);
            String type = nodeUser.getType();
            entity.setJoinTitle(StrUtil.format("{}：{}等{}人/部门",
                    IBaseEnum.getLabelByValue(type, NodeUserTypeEnum.class),
                    nodeUser.getName(), joinUserList.size()));
            entity.setCode(mainCode);
            entity.setBizCode(bizCode);


            mainService.save(entity);
        }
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

        List<PeopleRelationDetail> list = this.lambdaQuery()
                .eq(PeopleRelationDetail::getBizCode, bizCode)
                .eq(PeopleRelationDetail::getMainCode, mainCode)
                .list();

        if(CollUtil.isEmpty(list)){
            return R.fail("数据不存在");
        }
        Map<String, UserDto> userDtoMap=new HashMap<>();
        Map<String, DeptDto> deptDtoMap=new HashMap<>();


        //所有用户信息
        Set<String> userIdSet = list.stream().filter(w -> StrUtil.equals(w.getType(),
                NodeUserTypeEnum.USER.getValue())).map(PeopleRelationDetail::getTypeId).collect(Collectors.toSet());

        if(CollUtil.isNotEmpty(userIdSet)){
            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet);
            userDtoMap.putAll(stringUserDtoMap);
        }
        //所有部门信息
        List<String> deptIdList = list.stream().filter(w -> StrUtil.equals(w.getType(),
                NodeUserTypeEnum.DEPT.getValue())).map(PeopleRelationDetail::getTypeId).collect(Collectors.toList());

        if(CollUtil.isNotEmpty(deptIdList)){
            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
            deptDtoMap.putAll(deptList.stream().collect(Collectors.toMap(DeptDto::getId, w->w)));
        }

        CreatePeopleRelationDetailDto dto=new CreatePeopleRelationDetailDto();
        {
            List<PeopleRelationDetail> collect = list.stream().filter(w -> StrUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.HANDLE.getValue())).collect(Collectors.toList());

            List<NodeUser> nodeUserList=new ArrayList<>();

            for (PeopleRelationDetail peopleRelationDetail : collect) {
                String name =StrUtil.equals(peopleRelationDetail.getType(),NodeUserTypeEnum.USER.getValue())?
                        userDtoMap.get(peopleRelationDetail.getTypeId()).getName():
                        deptDtoMap.get(peopleRelationDetail.getTypeId()).getName()
                        ;

                String avatar =StrUtil.equals(peopleRelationDetail.getType(),NodeUserTypeEnum.USER.getValue())?
                        userDtoMap.get(peopleRelationDetail.getTypeId()).getAvatarUrl():
                        null
                        ;
                NodeUser nodeUser =
                        NodeUser.builder().id(peopleRelationDetail.getTypeId()).type(peopleRelationDetail.getType())
                                .name(name)
                                .avatar(avatar)
                                .selected(true).build();
                nodeUserList.add(nodeUser);
            }
            dto.setHandleUserList(nodeUserList);

        }
        {
            List<PeopleRelationDetail> collect = list.stream().filter(w -> StrUtil.equals(w.getBizType(),
                    PeopleRelationDetailBizTypeEnum.JOIN.getValue())).collect(Collectors.toList());

            List<NodeUser> nodeUserList=new ArrayList<>();

            for (PeopleRelationDetail peopleRelationDetail : collect) {
                String name =StrUtil.equals(peopleRelationDetail.getType(),NodeUserTypeEnum.USER.getValue())?
                        userDtoMap.get(peopleRelationDetail.getTypeId()).getName():
                        deptDtoMap.get(peopleRelationDetail.getTypeId()).getName()
                        ;
                String avatar =StrUtil.equals(peopleRelationDetail.getType(),NodeUserTypeEnum.USER.getValue())?
                        userDtoMap.get(peopleRelationDetail.getTypeId()).getAvatarUrl():
                      null
                        ;
                NodeUser nodeUser =
                        NodeUser.builder().id(peopleRelationDetail.getTypeId()).type(peopleRelationDetail.getType())
                                .name(name)
                                .avatar(avatar)
                                .selected(true).build();
                nodeUserList.add(nodeUser);
            }
            dto.setJoinUserList(nodeUserList);

        }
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
    public R delete(String bizCode, List<String> mainCodeList) {
        this.lambdaUpdate()
                .eq(PeopleRelationDetail::getBizCode,bizCode)
                .in(PeopleRelationDetail::getMainCode,mainCodeList).remove();
        mainService.lambdaUpdate()
                .eq(PeopleRelationMain::getBizCode,bizCode)
                .in(PeopleRelationMain::getCode,mainCodeList).remove();
        return R.success();
    }

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
}
