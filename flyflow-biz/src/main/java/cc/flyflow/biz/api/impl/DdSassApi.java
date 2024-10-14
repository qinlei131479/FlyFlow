package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.ICombinationGroupService;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.sync.api.third.MessageApi;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.URLEncodeUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue =FlyFlowConstant.AppPlatformClass.DD_SASS, matchIfMissing = false)
public class DdSassApi implements ApiStrategy, InitializingBean {
    @Resource
    private ILocalUserFieldService userFieldService;
    @Resource
    private ILocalUserFieldDataService userFieldDataService;
    @Resource
    private ILocalPostService localPostService;


    @Resource
    private ILocalUserPostService userPostService;

    @Resource
    private ILocalUserLabelService userLabelService;
    @Resource
    private ILocalLabelGroupService labelGroupService;

    @Resource
    private ILocalLabelService labelService;
    @Autowired
    private ILocalDictTypeService localDictTypeService;
    @Autowired
    private ILocalDictService localDictService;


    @Resource
    private ILocalTenantService localTenantService;


    @Resource
    private ILocalRoleService localRoleService;


    @Resource
    private ILocalUserRoleService localUserRoleService;


    @Resource
    private ICombinationGroupService combinationGroupService;


    @Resource
    private ILocalDeptService localDeptService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private ILocalDeptUserService localDeptUserService;

    @Resource
    private ILocalUserService localUserService;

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
        return null;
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
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        List<UserRole> userRoleList = localUserRoleService.lambdaQuery().eq(UserRole::getUserId, userId).list();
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
        return Collections.emptyList();
    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @return
     */
    @Override
    public List<DeptDto> loadChildDept(String deptId,Integer level,Integer maxLevel) {
        return Collections.emptyList();
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    @Override
    public List<DeptDto> batchLoadChildDept(List<String> deptIdList) {
        return Collections.emptyList();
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
        userDto.setDeptIdList(localDeptUserService.queryDeptIdList(userId, tenantId));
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
        Map<String, List<String>> m = localDeptUserService.queryDeptIdList(CollUtil.newArrayList(userIdList));

        List<User> list = localUserService.lambdaQuery().in(User::getId, userIdList).list();

        Map<String, UserDto> map = new HashMap<>();

        for (User user : list) {
            UserDto userDto = BeanUtil.copyProperties(user, UserDto.class);
            userDto.setDeptIdList(m.get(user.getId()));
            map.put(String.valueOf(user.getId()), userDto);
        }
        return map;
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
//        DdHttpUtil.post(new HashMap<>(), "/base/loadRemoteData");
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        LoginUrlDto build = LoginUrlDto.builder().innerUrl(true).url("/ddsasslogin").build();

        return build;

    }


    /**
     * 获取登录参数
     *
     * @return
     */
    @SneakyThrows
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {

        if (paramMap == null) {
            paramMap = new HashMap<>();
        }
        String type = MapUtil.getStr(paramMap, "type");


//        DdProperties ddProperties = SpringUtil.getBean(DdProperties.class);

        String visitWebUrl = SpringUtil.getProperty("dd.config.visit-web-url");
        String appKey = SpringUtil.getProperty("dd.config.app-key");


        cn.hutool.core.lang.Dict set = Dict.create()
                .set("redirect_uri", URLEncodeUtil.encode(visitWebUrl))
                .set("client_id",appKey)
                .set("scope", "openid")
                .set("response_type", "code")
                .set("prompt", "consent");
        return set;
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
        return Collections.emptyList();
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
        List<cc.flyflow.biz.entity.Dict> data = localDictService.listDictOptions(typeCode, keywords).getData();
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
        return null;
    }

    @Resource
    private MessageApi messageApi;

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

//        MessageRequestService messageRequestService = SpringUtil.getBean(MessageRequestService.class);
//        messageRequestService.send(messageDto, null, null);

        messageApi.sendMsg(messageDto);


    }

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {

        String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.DD_SASS_LOGIN_TOKEN, token);

        ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
        String o = opsForValue.get(redisKey);
        if (o != null) {
            return o;
        }
        Object obj = SpringUtil.getBean("userRequestService");
        Object getUserInfo = ReflectUtil.invoke(obj, "getUserInfo", token);

        Object getUserid = ReflectUtil.invoke(getUserInfo, "getUserid");

        log.info("获取用户id:{} {}", token, getUserid);
        String str = Convert.toStr(getUserid);

        if (getUserid != null) {
            opsForValue.set(redisKey, str, Duration.ofDays(1));
        }

        return str;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.DD_SASS);
    }


}
