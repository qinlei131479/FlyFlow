package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.mapper.DeptMapper;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.ICombinationGroupService;
import cc.flyflow.biz.utils.DeptUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.sync.api.third.MessageApi;
import cc.flyflow.common.sync.api.third.UserApi;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.LOCAL, matchIfMissing = false)
public class LocalApi implements ApiStrategy, InitializingBean {

    @Resource
    private ICombinationGroupService combinationGroupService;

    @Resource
    private ILocalUserRoleService userRoleService;

    @Resource
    private ILocalUserPostService userPostService;

    @Resource
    private ILocalUserLabelService userLabelService;

    @Resource
    private ILocalUserFieldService userFieldService;
    @Resource
    private ILocalUserFieldDataService userFieldDataService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private ILocalRoleService localRoleService;
    @Resource
    private ILocalPostService localPostService;
    @Resource
    private ILocalDeptService localDeptService;
    @Resource
    private ILocalUserService localUserService;

    @Resource
    private ILocalDeptUserService deptUserService;

    @Value("${login.captcha}")
    private Boolean captcha;


    @Resource
    private ILocalLabelGroupService labelGroupService;

    @Resource
    private ILocalLabelService labelService;
    @Autowired
    private ILocalTenantService localTenantService;
    @Autowired
    private ILocalDictTypeService localDictTypeService;
    @Autowired
    private ILocalDictService localDictService;
    @Autowired
    private DeptMapper deptMapper;

    @Value("${mysql8Plus}")
    private boolean mysql8Plus;

    /**
     * 初始化数据
     */
    @Override
    public void initData() {

    }

    /**
     * 获取部门的根节点id
     *
     * @return
     */
    @Override
    public String getDeptRootId() {
        String rootId = SpringUtil.getProperty("dept.rootId");

        return rootId;
    }

    /**
     * 账号密码登录
     *
     * @param password 密码
     * @param account  账号
     * @return 用户id
     */
    @Override
    public String loginWeb(String password, String account) {
        String pwd = SecureUtil.md5(password);

        User u = localUserService.lambdaQuery()
                .eq(User::getPhone, account)
                .eq(User::getPassword, pwd)
                .eq(User::getStatus, StatusEnum.ENABLE.getValue())

                .one();
        if (u != null) {
            return String.valueOf(u.getId());
        }

        return null;
    }

    /**
     * 查询用户列表
     *
     * @param userQueryDto
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryUserList(UserQueryDto userQueryDto) {
        return localUserService.queryLocalList(userQueryDto);
    }

    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public List<UserPropertyDto> queryUserPropertyList(UserQueryDto userQueryDto) {
        R<List<UserPropertyDto>> listR = combinationGroupService.queryUserListByDeptIdListAndRoleIdList(userQueryDto.getDeptIdList(),
                userQueryDto.getRoleIdList(), userQueryDto.getPostIdList(), userQueryDto.getLabelIdList());
        return listR.getData();
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        List<UserRole> userRoleList = userRoleService.lambdaQuery().eq(UserRole::getUserId, userId).list();
        Set<String> roleIdSet = userRoleList.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
        return CollUtil.newArrayList(roleIdSet);
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPostIdListByUserId(String userId) {
        List<UserPost> userPostList = userPostService.lambdaQuery().eq(UserPost::getUserId, userId).list();
        Set<String> postIdSet = userPostList.stream().map(UserPost::getPostId).collect(Collectors.toSet());
        return CollUtil.newArrayList(postIdSet);
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    @Override
    public List<List<String>> loadLabelIdListByUserId(String userId) {
        List<UserLabel> userLabelList = userLabelService.lambdaQuery().eq(UserLabel::getUserId, userId).list();
        List<List<String>> list = new ArrayList<>();
        for (UserLabel userLabel : userLabelList) {
            list.add(CollUtil.newArrayList(userLabel.getLabelGroupKey(), userLabel.getLabelKey()));
        }
        return list;
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        List<Role> roleList = localRoleService.lambdaQuery().list();


        List<RoleDto> roleDtoList = new ArrayList<>();
        for (Role role : roleList) {
            RoleDto roleDto = RoleDto.builder().id(role.getKey())
                    .name(role.getName())
                    .status(role.getStatus())
                    .build();
            roleDtoList.add(roleDto);

        }

        return roleDtoList;
    }

    /**
     * 获取所有的岗位
     *
     * @return
     */
    @Override
    public List<PostDto> loadAllPost() {
        List<Post> postList = localPostService.lambdaQuery().list();


        List<PostDto> postDtoList = new ArrayList<>();
        for (Post post : postList) {
            PostDto roleDto = PostDto.builder().id(post.getKey())
                    .name(post.getName())
                    .status(post.getStatus())
                    .build();
            postDtoList.add(roleDto);

        }

        return postDtoList;
    }

    /**
     * 加载所有的标签组
     *
     * @return
     */
    @Override
    public List<LabelGroupDto> loadAllLabelGroup() {
        List<LabelGroup> labelGroupList = labelGroupService.lambdaQuery().list();
        List<Label> labelList = labelService.lambdaQuery().list();


        List<LabelGroupDto> labelGroupDtoList = new ArrayList<>();
        for (LabelGroup labelGroup : labelGroupList) {

            List<Label> labels = labelList.stream().filter(w -> StrUtil.equals(w.getLabelGroupKey(), labelGroup.getKey())).collect(Collectors.toList());

            List<LabelDto> labelDtoList = new ArrayList<>();
            for (Label label : labels) {
                LabelDto labelDto = LabelDto.builder().id(String.valueOf(label.getKey())).name(label.getName()).build();
                labelDtoList.add(labelDto);
            }

            LabelGroupDto labelGroupDto = LabelGroupDto.builder().id(labelGroup.getKey())
                    .name(labelGroup.getName())
                    .status(labelGroup.getStatus())
                    .labelList(labelDtoList)
                    .build();
            labelGroupDtoList.add(labelGroupDto);

        }

        return labelGroupDtoList;
    }

    /**
     * 获取所有的部门
     *
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        List<Dept> deptList = localDeptService.lambdaQuery()
                .eq(parentDeptId != null, Dept::getParentId, parentDeptId)
                .list();
        List<DeptDto> deptDtoList = new ArrayList<>();
        for (Dept dept : deptList) {
            DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
            deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(dept.getId())));
            deptDtoList.add(deptDto);
        }

        return deptDtoList;
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @return
     */
    @Override
    public List<DeptDto> loadParentDept(String deptId) {
        List<DeptDto> deptDtoList = new ArrayList<>();

        if (mysql8Plus) {
            List<Dept> deptList = deptMapper.selectParentDeptList(deptId);
            for (Dept dept : deptList) {
                DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
                deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(dept.getId())));
                deptDtoList.add(deptDto);
            }

        } else {
            List<Dept> deptList = localDeptService.lambdaQuery()
                    .list();
            List<DeptDto> allDept = BeanUtil.copyToList(deptList, DeptDto.class);
            List<DeptDto> parentDeptList = DeptUtil.selectParentByDept(deptId, allDept);
            for (DeptDto deptDto : parentDeptList) {
                deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(deptDto.getId())));
            }
            deptDtoList.addAll(parentDeptList);
        }


        return deptDtoList;
    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @return
     */
    @Override
    public List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel) {
        List<DeptDto> deptDtoList = new ArrayList<>();

        if (mysql8Plus) {

            String deptIdTemp=null;
            List<String> deptIdList=null;

            if(StrUtil.isNotBlank(deptId)){
                // 判断根节点
                if(StrUtil.equals(deptId,getDeptRootId())){
                    deptIdTemp=null;
                    deptIdList=new ArrayList<>();

                    List<Dept> list = localDeptService.lambdaQuery().eq(Dept::getParentId, deptId).list();
                    for (Dept dept : list) {
                        deptIdList.add(dept.getId());
                    }

                }else{
                    deptIdTemp=deptId;
                }

            }

            List<DeptVO> deptList = deptMapper.selectChildDeptList(deptIdTemp, level, maxLevel,deptIdList);
            for (DeptVO dept : deptList) {
                DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
//                deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(dept.getId())));
                String leaderIdStr = dept.getLeaderIdStr();
                if(StrUtil.isNotBlank(leaderIdStr)){
                    List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                    deptDto.setLeaderUserIdList(split);
                }else{
                    deptDto.setLeaderUserIdList(new ArrayList<>());
                }
                deptDtoList.add(deptDto);
            }
        } else if (level == null && maxLevel == null) {
            List<Dept> deptList = localDeptService.lambdaQuery()
                    .list();
            List<DeptDto> allDept = BeanUtil.copyToList(deptList, DeptDto.class);
            List<DeptDto> childrenDeptList = DeptUtil.selectChildrenByDept(deptId, allDept);
            for (DeptDto deptDto : childrenDeptList) {
                deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(deptDto.getId())));
            }
            deptDtoList.addAll(childrenDeptList);
        } else if (level != null) {

            List<Dept> deptList = localDeptService.lambdaQuery()
                    .list();
            List<DeptDto> allDept = BeanUtil.copyToList(deptList, DeptDto.class);
            Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() == level) {
                    DeptDto deptDto = allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().get();
                    deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(deptDto.getId())));

                    deptDtoList.add(deptDto);
                }
            }
        } else if (maxLevel != null) {
            List<Dept> deptList = localDeptService.lambdaQuery()
                    .list();
            List<DeptDto> allDept = BeanUtil.copyToList(deptList, DeptDto.class);
            Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() <= maxLevel) {
                    DeptDto deptDto =
                            allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().orElse(null);
                    if (deptDto != null) {
                        deptDto.setLeaderUserIdList(deptLeaderService.queryLeaderIdList(String.valueOf(deptDto.getId())));
                        deptDtoList.add(deptDto);
                    }
                }
            }

        }


        return deptDtoList;
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    @Override
    public List<DeptDto> batchLoadChildDept(List<String> deptIdList) {

        List<DeptDto> deptDtoList = new ArrayList<>();

        if(CollUtil.isEmpty(deptIdList)){
            return deptDtoList;
        }


        if(mysql8Plus) {
            List<DeptVO> deptList = deptMapper.selectChildDeptList(null, null, null, deptIdList);
            for (DeptVO dept : deptList) {
                DeptDto deptDto = BeanUtil.copyProperties(dept, DeptDto.class);
                String leaderIdStr = dept.getLeaderIdStr();
                if (StrUtil.isNotBlank(leaderIdStr)) {
                    List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                    deptDto.setLeaderUserIdList(split);
                } else {
                    deptDto.setLeaderUserIdList(new ArrayList<>());
                }
                deptDtoList.add(deptDto);
            }
        }else{
            List<DeptDto> allDept = this.loadAllDept(null);
            for (String deptId : deptIdList) {
                List<DeptDto> deptList = DeptUtil.selectChildrenByDept(deptId, allDept);
                for (DeptDto deptDto : deptList) {
                    boolean b = deptDtoList.stream().anyMatch(w -> StrUtil.equals(w.getId(), deptDto.getId()));
                    if(!b){
                        deptDtoList.add(deptDto);
                    }
                }
            }

        }
        return deptDtoList;
    }

    /**
     * 根据部门获取部门下的用户集合
     *
     * @param deptId 部门id
     * @return
     */
    @Override
    public List<UserDto> loadUserByDept(String deptId) {

        MPJLambdaWrapper<User> lambdaQueryWrapper = new MPJLambdaWrapper<User>()
                .selectAll(User.class)

                .leftJoin(DeptUser.class, DeptUser::getUserId, User::getId)

                .eq(DeptUser::getDeptId, deptId);
        List<User> userList = localUserService.selectJoinList(User.class, lambdaQueryWrapper);


        return BeanUtil.copyToList(userList, UserDto.class);
    }


    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public UserDto getUser(String userId, String tenantId) {
        User user = localUserService.lambdaQuery().eq(User::getId, userId).eq(StrUtil.isNotBlank(tenantId), User::getTenantId,
                tenantId).one();
        if (user == null) {
            return null;
        }
        UserDto userDto = BeanUtil.copyProperties(user, UserDto.class);
        userDto.setDeptIdList(deptUserService.queryDeptIdList(userId, tenantId));
        return userDto;
    }

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    @Override
    public List<String> getChildUserIdList(String userId) {
        List<User> list = localUserService.lambdaQuery().eq(User::getParentId, userId).list();
        return list.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
    }

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @return
     */
    @Override
    public Map<String, UserDto> batchGetUser(Set<String> userIdList) {
        if (CollUtil.isEmpty(userIdList)) {
            return new HashMap<>();
        }

        //查询数据库  key是用户id
        Map<String, List<String>> m = deptUserService.queryDeptIdList(CollUtil.newArrayList(userIdList));

        List<User> list = localUserService.lambdaQuery().in(User::getId, userIdList).list();

        Map<String, UserDto> map = new HashMap<>();

        for (User user : list) {
            UserDto userDto = BeanUtil.copyProperties(user, UserDto.class);
            userDto.setDeptIdList(m.get(user.getId()));
            map.put(String.valueOf(user.getId()), userDto);
        }
        return map;
    }


    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<DeptDto> getDeptList(List<String> deptIdList) {


        List<Dept> deptList = localDeptService.lambdaQuery().in(Dept::getId, deptIdList).list();

        List<DeptDto> deptDtoList = BeanUtil.copyToList(deptList, DeptDto.class);

        List<DeptLeader> deptLeaderList = deptLeaderService.lambdaQuery().in(DeptLeader::getDeptId, deptIdList).list();
        for (DeptDto deptDto : deptDtoList) {
            List<String> userIdList = deptLeaderList.stream().filter(w -> StrUtil.equals(w.getDeptId(), deptDto.getId()))
                    .map(DeptLeader::getUserId).collect(Collectors.toList());
            deptDto.setLeaderUserIdList(userIdList);
        }


        return deptDtoList;
    }

    @Override
    public List<UserDto> searchUser(String name) {
        List<User> userList = localUserService.lambdaQuery().and(k ->
                k.like(User::getPinyin, name)
                        .or(w -> w.like(User::getPy, name))
                        .or(w -> w.like(User::getName, name))
        ).list();

        return BeanUtil.copyToList(userList, UserDto.class);
    }

    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {
        Object loginIdByToken = UserUtil.getUserIdByToken(token);
        return loginIdByToken == null ? null : loginIdByToken.toString();
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        List<UserField> list = userFieldService.lambdaQuery().list();
        return BeanUtil.copyToList(list, UserFieldDto.class);
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        List<UserFieldData> userFieldDataList = userFieldDataService.lambdaQuery().eq(UserFieldData::getUserId, userId).list();
        Map<String, String> collect = userFieldDataList.stream().collect(Collectors.toMap(UserFieldData::getKey, UserFieldData::getData));
        return collect;
    }


    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {

    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        return LoginUrlDto.builder().innerUrl(true).url("/aplogin").captcha(captcha).build();
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {
        return new HashMap<>();
    }

    @Autowired(required = false)
    private UserApi userApi;
    @Autowired(required = false)
    private MessageApi messageApi;

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

        String userId = messageDto.getUserId();

        UserDto userDto = this.getUser(userId, TenantUtil.get());
        String phone = userDto.getPhone();

        if (StrUtil.isBlank(phone)) {
            return;
        }
        UserDto startUser = this.getUser(messageDto.getStartUserId(), TenantUtil.get());


        if (userApi != null && messageApi != null) {

            String startUserPhone = startUser.getPhone();

            if (StrUtil.isNotBlank(startUserPhone)) {
                String userIdByPhone = userApi.getUserIdByPhone(startUserPhone);
                if (StrUtil.isNotBlank(userIdByPhone)) {
                    messageDto.setStartUserId(userIdByPhone);
                }
            }
            String userIdByPhone = userApi.getUserIdByPhone(phone);
            if (userIdByPhone != null) {
                messageDto.setUserId(userIdByPhone);
                messageApi.sendMsg(messageDto);
            }

        }


    }

    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    @Override
    public TenantDto getTenant(String tenantId) {
        Tenant tenant = localTenantService.lambdaQuery().eq(Tenant::getTenantId, tenantId).one();
        if (tenant == null) {
            return null;
        }
        TenantDto tenantDto = new TenantDto();
        tenantDto.setTenantId(tenant.getTenantId());
        tenantDto.setName(tenant.getName());
        tenantDto.setStatus(tenant.getStatus());

        return tenantDto;
    }

    /**
     * 根据手机号查询用户所在的租户
     *
     * @param phone
     * @return
     */
    @Override
    public List<TenantDto> queryUserTenantListByPhone(String phone) {

        List<TenantDto> tenantDtoList = new ArrayList<>();

        List<Tenant> tenantList = localTenantService.lambdaQuery().eq(Tenant::getStatus, StatusEnum.ENABLE.getValue()).list();
        for (Tenant tenant : tenantList) {
            TenantUtil.put(tenant.getTenantId());

            Long count = localUserService.lambdaQuery()
                    .eq(User::getPhone, phone)
                    .eq(User::getStatus, StatusEnum.ENABLE.getValue())
                    .count();
            if (count > 0) {
                TenantDto tenantDto = new TenantDto();
                tenantDto.setTenantId(tenant.getTenantId());
                tenantDto.setName(tenant.getName());
                tenantDto.setStatus(tenant.getStatus());


                tenantDtoList.add(tenantDto);
            }

        }

        return tenantDtoList;
    }

    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    @Override
    public List<DictTypeDto> queryDictTypeList(String keywords, String dataType) {
        DictTypeQueryVO queryParams = new DictTypeQueryVO();
        queryParams.setKeywords(keywords);
        queryParams.setDataType(dataType);


        List<DictType> data = localDictTypeService.getDictTypePage(queryParams).getData();
        return BeanUtil.copyToList(data, DictTypeDto.class);
    }

    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    @Override
    public List<DictDto> queryDictList(String keywords, String typeCode) {
        List<Dict> data = localDictService.listDictOptions(typeCode, keywords).getData();
        return BeanUtil.copyToList(data, DictDto.class);
    }

    /**
     * 分页查询租户列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public PageResultDto<TenantDto> queryTenantList(PageQueryDto pageQueryDto) {
        return localTenantService.queryTenantList(pageQueryDto);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.LOCAL);
    }
}
