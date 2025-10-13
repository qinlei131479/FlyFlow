package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.DeptApi;
import cc.flyflow.inner.api.config.InnerConfig;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.convert.DeptConvert;
import cc.flyflow.upms.dto.response.DbDeptInnerVO;
import cc.flyflow.upms.entity.Dept;
import cc.flyflow.upms.entity.DeptLeader;
import cc.flyflow.upms.mapper.DeptMapper;
import cc.flyflow.upms.service.ILocalDeptLeaderService;
import cc.flyflow.upms.service.ILocalDeptService;
import cc.flyflow.upms.utils.DeptUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @className: DeptApiImpl
 * @author: zhj
 * @date: 2025/9/28 11:17
 * @Version: 1.0
 * @description:
 */
@Component
public class DeptApiImpl implements DeptApi {
    /**
     * 查询下级的部门 包括本部门
     *
     * @param deptId   部门id
     * @param level    指定的层级
     * @param maxLevel 最大层级
     * @return
     */
    @Override
    public List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel) {


        List<DeptDto> deptDtoList = new ArrayList<>();

        //是否内部支持递归查询
        Boolean supportRecursionAtDb = InnerConfig.getInstance().getSupportRecursionRtDb();


        if (supportRecursionAtDb.booleanValue()) {

            loadChildDeptByDbTool(deptId, level, maxLevel, deptDtoList);
        } else if (level == null && maxLevel == null) {

            loadChildDeptOfMemory(deptId, deptDtoList);
        } else if (level != null) {

            loadChildDeptOfMemoryOfLevel(deptId, level, deptDtoList);
        } else {


            loadChildDeptOfMemoryOfMaxLevel(deptId, maxLevel, deptDtoList);

        }


        return deptDtoList;
    }

    /**
     * 获取指定部门下的所有部门
     * @param deptId
     * @param maxLevel 最大层级
     * @param deptDtoList
     */
    private void loadChildDeptOfMemoryOfMaxLevel(String deptId, Integer maxLevel, List<DeptDto> deptDtoList) {
        List<DeptDto> allDept = loadAllDept(null, null);

        Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= maxLevel) {
                DeptDto deptDto =
                        allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().orElse(null);
                if (deptDto != null) {
                    deptDtoList.add(deptDto);
                }
            }
        }
    }

    /**
     * 获取下级部门  指定层级
     * @param deptId
     * @param level 指定层级
     * @param deptDtoList
     */
    private void loadChildDeptOfMemoryOfLevel(String deptId, Integer level, List<DeptDto> deptDtoList) {
        List<DeptDto> allDept = loadAllDept(null, null);


        Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() == level.intValue()) {
                DeptDto deptDto = allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().orElse(null);

                deptDtoList.add(deptDto);
            }
        }
    }

    /**
     * 加载所有下级部门
     * @param deptId
     * @param deptDtoList
     */
    private void loadChildDeptOfMemory(String deptId, List<DeptDto> deptDtoList) {
        List<DeptDto> allDept = loadAllDept(null, null);


        List<DeptDto> childrenDeptList = DeptUtil.selectChildrenByDept(deptId, allDept);

        deptDtoList.addAll(childrenDeptList);
    }

    /**
     * 使用数据库递归查询下级部门
     *
     * @param deptId
     * @param level
     * @param maxLevel
     * @param deptDtoList
     */
    private void loadChildDeptByDbTool(String deptId, Integer level, Integer maxLevel,
                                       List<DeptDto> deptDtoList) {
        String rootId = SpringUtil.getProperty("dept.rootId");
        ILocalDeptService localDeptService = SpringUtil.getBean(ILocalDeptService.class);
        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        String deptIdTemp = null;
        List<String> deptIdList = null;

        if (CharSequenceUtil.isNotBlank(deptId)) {
            // 判断根节点
            if (CharSequenceUtil.equals(deptId, rootId)) {
                deptIdTemp = null;
                deptIdList = new ArrayList<>();

                List<Dept> list = localDeptService.list(QueryWrapper.create().eq(Dept::getParentId, deptId));
                for (Dept dept : list) {
                    deptIdList.add(dept.getId());
                }

            } else {
                deptIdTemp = deptId;
            }

        }

        List<DbDeptInnerVO> deptList = deptMapper.selectChildDeptList(deptIdTemp, level, maxLevel, deptIdList,
                TenantUtil.get());
        buildDtoList(deptDtoList, deptConvert, deptList);
    }

    /**
     * 根据父级id获取所有的部门
     * 若父级id为空 则获取所有的部门
     *
     * @param parentDeptId 父级id
     * @param tenantId
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId, String tenantId) {
        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        String currentTenantId = CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get());

        List<DbDeptInnerVO> list = TenantManager.withoutTenantCondition(() -> deptMapper.list(parentDeptId, currentTenantId));

        List<DeptDto> deptDtoList = new ArrayList<>();

        buildDtoList(deptDtoList, deptConvert, list);


        return deptDtoList;
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @param tenantId
     * @return
     */
    @Override
    public List<DeptDto> loadParentDept(String deptId, String tenantId) {
        List<DeptDto> deptDtoList = new ArrayList<>();

        Boolean supportRecursionAtDb = InnerConfig.getInstance().getSupportRecursionRtDb();

        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        String currentTenantId = CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get());


        if (supportRecursionAtDb.booleanValue()) {


            List<DbDeptInnerVO> dbDeptInnerVOS = deptMapper.selectParentDeptList(deptId, currentTenantId);

            buildDtoList(deptDtoList, deptConvert, dbDeptInnerVOS);

            deptDtoList = CollUtil.reverseNew(deptDtoList);


        } else {

            List<DeptDto> allDept = loadAllDept(null, currentTenantId);
            List<DeptDto> parentDeptList = DeptUtil.selectParentByDept(deptId, allDept);

            deptDtoList.addAll(parentDeptList);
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

        if (CollUtil.isEmpty(deptIdList)) {
            return deptDtoList;
        }

        Boolean supportRecursionAtDb = InnerConfig.getInstance().getSupportRecursionRtDb();

        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        if (supportRecursionAtDb.booleanValue()) {
            //数据库支持递归
            List<DbDeptInnerVO> deptList = deptMapper.selectChildDeptList(null, null, null, deptIdList,
                    TenantUtil.get());
            buildDtoList(deptDtoList, deptConvert, deptList);
        } else {
            List<DeptDto> allDept = this.loadAllDept(null, null);
            for (String deptId : deptIdList) {
                List<DeptDto> deptList = DeptUtil.selectChildrenByDept(deptId, allDept);
                for (DeptDto deptDto : deptList) {
                    boolean b = deptDtoList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), deptDto.getId()));
                    if (!b) {
                        deptDtoList.add(deptDto);
                    }
                }
            }

        }
        return deptDtoList;
    }

    private void buildDtoList(List<DeptDto> deptDtoList, DeptConvert deptConvert, List<DbDeptInnerVO> deptList) {
        for (DbDeptInnerVO dept : deptList) {
            DeptDto deptDto = deptConvert.toDto(dept);
            String leaderIdStr = dept.getLeaderIdStr();
            if (CharSequenceUtil.isNotBlank(leaderIdStr)) {
                List<String> split = CharSequenceUtil.split(leaderIdStr, StringPool.COMMA);
                deptDto.setLeaderUserIdList(split);
            } else {
                deptDto.setLeaderUserIdList(new ArrayList<>());
            }
            deptDtoList.add(deptDto);
        }
    }

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<DeptDto> getDeptList(List<String> deptIdList) {

        ILocalDeptService localDeptService = SpringUtil.getBean(ILocalDeptService.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);
        ILocalDeptLeaderService deptLeaderService = SpringUtil.getBean(ILocalDeptLeaderService.class);

        List<Dept> deptList = localDeptService.list(QueryWrapper.create().in(Dept::getId, deptIdList));


        List<DeptDto> deptDtoList = deptConvert.toDtoList(deptList);

        List<DeptLeader> deptLeaderList = deptLeaderService.list(QueryWrapper.create().in(DeptLeader::getDeptId, deptIdList));
        for (DeptDto deptDto : deptDtoList) {
            List<String> userIdList = deptLeaderList.stream().filter(w -> CharSequenceUtil.equals(w.getDeptId(), deptDto.getId()))
                    .map(DeptLeader::getUserId).collect(Collectors.toList());
            deptDto.setLeaderUserIdList(userIdList);
        }


        return deptDtoList;
    }

}
