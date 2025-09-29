package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.*;
import cc.flyflow.outer.api.dto.IndexPageStatistics;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.vote.VoteResultParamDto;

public interface IBaseService {


    /**
     * 修改前端版本号
     *
     * @param webVersionVO
     * @return
     */
    R setWebVersion(WebVersionVO webVersionVO);

    /**
     * 获取当前系统前端版本号
     *
     * @return
     */
    R getWebVersion();

    /**
     * 首页数据
     *
     * @return
     */
    R<IndexPageStatistics> index();

    /**
     * 获取所有地区数据
     *
     * @return
     */
    R areaList();

    /**
     * 同步数据
     *
     * @return
     */
    R loadRemoteData();

    /**
     * 加载所有部门数据
     *
     * @return
     */
    R loadRemoteDept();

    /**
     * 同步所有用户数据
     *
     * @return
     */
    R loadRemoteUser(String phone);

    /**
     * 格式化流程显示
     *
     * @param nodeFormatParamVo
     * @return
     */
    R<NodeFormatResultVo> formatStartNodeShow(NodeFormatParamVo nodeFormatParamVo);

    /**
     * 查询头部显示数据
     *
     * @param nodeFormatParamVo
     * @return
     */
    R<TaskHeaderShowResultVO> queryHeaderShow(QueryFormListParamVo nodeFormatParamVo);

    /**
     * 获取任务操作列表
     *
     * @param taskId
     * @return
     */
    R<TaskOperDataResultVO> queryTaskOperData(String taskId);

    /**
     * 查询打印数据
     *
     * @param processInstanceId
     * @param ccId
     * @return
     */
    R<PrintDataResultVO> queryPrintData(String processInstanceId, String ccId);

    /**
     * 获取用户默认的所有签署合同的印章url
     *
     * @return
     */
    R getUserSignContractUrl(String taskId);

    /**
     * 查询投票结果信息
     *
     * @param taskParamDto
     * @return
     */
    R queryVoteResult(VoteResultParamDto taskParamDto);

    /**
     * 查询投票的选项的统计数据
     *
     * @param taskParamDto
     * @return
     */
    R queryVoteSelectResult(VoteResultParamDto taskParamDto);
}
