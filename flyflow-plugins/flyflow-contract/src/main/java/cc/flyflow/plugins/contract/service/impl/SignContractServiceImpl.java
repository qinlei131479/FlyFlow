package cc.flyflow.plugins.contract.service.impl;

import cc.flyflow.plugins.contract.dto.request.SignContractDto;
import cc.flyflow.plugins.contract.dto.response.CertInfoInnerVo;
import cc.flyflow.plugins.contract.dto.response.PdfInfo;
import cc.flyflow.plugins.contract.dto.response.QuerySignContractInfo;
import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractUserRecordService;
import cc.flyflow.plugins.contract.service.ISignContractService;
import cc.flyflow.plugins.contract.utils.PdfUtil;
import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.api.biz.ParamDataApi;
import cc.flyflow.inner.api.api.cert.CorpCertApi;
import cc.flyflow.inner.api.api.cert.PersonalCertApi;
import cc.flyflow.inner.api.api.core.TaskApi;
import cc.flyflow.inner.api.dto.response.cert.SignCorpCertInfo;
import cc.flyflow.inner.api.dto.response.cert.SignPersonalCertInfo;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.SealMethodEnum;
import cc.flyflow.outer.api.constants.SignResultEnum;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;
import cc.flyflow.outer.api.dto.TaskResultDto;
import cc.flyflow.inner.api.dto.node.SignContractNode;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.lock.annotation.Lock4j;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.resrun.sdk.enums.APIResultEnum;
import org.resrun.sdk.enums.SDKSignTypeEnum;
import org.resrun.sdk.service.CalculatePositionService;
import org.resrun.sdk.service.SDKService;
import org.resrun.sdk.service.pojo.RealPositionProperty;
import org.resrun.sdk.utils.Base64;
import org.resrun.sdk.vo.base.SignLocation;
import org.resrun.sdk.vo.request.DocumentSignRequest;
import org.resrun.sdk.vo.response.DocumentSignResponse;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY;

/**
 * @className: SignContractServiceImpl
 * @author: xiaoge
 * @date: 2025/9/13 11:39
 * @Version: 1.0
 * @description:
 */
@Component
@AllArgsConstructor
public class SignContractServiceImpl implements ISignContractService {

    private final cc.flyflow.inner.api.api.biz.TaskApi bizTaskApi;
    @Resource
    private IProcessInstanceSignContractNodeFileRecordService processInstanceSignContractNodeFileRecordService;
    @Resource
    private CorpCertApi corpCertApi;
    @Resource
    private IProcessInstanceSignContractUserRecordService processInstanceSignContractUserRecordService;
    @Resource
    private PersonalCertApi personalCertApi;
    @Resource
    private ParamDataApi paramDataService;
    @Resource
    private CalculatePositionService calculatePositionService;
    @Resource
    private SDKService sdkService;
    @Resource
    private FileApi fileService;
    @Resource
    private TaskApi taskApi;

    /**
     * 查询签署合同的信息
     *
     * @param taskId 任务id
     * @return
     */
    @Override
    public R<QuerySignContractInfo> querySignContractInfo(String taskId) {
        R<TaskResultDto> taskResultDtoR = taskApi.queryTask(taskId, UserUtil.getCurrentUserId(), TenantUtil.get());
        if (!taskResultDtoR.isOk()) {
            return R.fail(taskResultDtoR.getMsg());
        }
        TaskResultDto taskResultDto = taskResultDtoR.getData();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask.booleanValue()) {
            //签署完成了
            ProcessInstanceSignContractUserRecord processInstanceSignContractUserRecord = processInstanceSignContractUserRecordService.queryChain()
                    .eq(ProcessInstanceSignContractUserRecord::getUserId, UserUtil.getCurrentUserId())
                    .eq(ProcessInstanceSignContractUserRecord::getTaskId, taskId)
                    .eq(ProcessInstanceSignContractUserRecord::getNodeUniqueId, taskResultDto.getNodeUniqueId())
                    .eq(ProcessInstanceSignContractUserRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                    .eq(ProcessInstanceSignContractUserRecord::getSignResult, SignResultEnum.SUCCESS.getValue())
                    .one();
            if (processInstanceSignContractUserRecord == null) {
                return R.fail("未查询到签署信息");
            }
            //pdf转图片
            String pdfUrl = processInstanceSignContractUserRecord.getSignUrl();
            List<String> list = PdfUtil.convertToPng(pdfUrl);

            QuerySignContractInfo querySignContractInfo = new QuerySignContractInfo();
            querySignContractInfo.setPdfUrl(pdfUrl);
            querySignContractInfo.setImgUrlList(list);
            querySignContractInfo.setEditable(false);
            querySignContractInfo.setNodeUniqueId(taskResultDto.getNodeUniqueId());
            return R.success(querySignContractInfo);

        }
        String nodeUniqueId = taskResultDto.getNodeUniqueId();
        //查询待签署的合同
        ProcessInstanceSignContractNodeFileRecord processInstanceSignContractNodeFileRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeUniqueId, nodeUniqueId)
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, false)
                .one();
        String pdfUrl = processInstanceSignContractNodeFileRecord.getFileUrl();
        //pdf转图片
        List<String> list = PdfUtil.convertToPng(pdfUrl);


        ProcessInstanceSignContractUserRecord processInstanceSignContractUserRecord = processInstanceSignContractUserRecordService.queryChain()
                .eq(ProcessInstanceSignContractUserRecord::getUserId, UserUtil.getCurrentUserId())
                .eq(ProcessInstanceSignContractUserRecord::getTaskId, taskId)
                .eq(ProcessInstanceSignContractUserRecord::getNodeUniqueId, taskResultDto.getNodeUniqueId())
                .eq(ProcessInstanceSignContractUserRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                .eq(ProcessInstanceSignContractUserRecord::getSignResult, SignResultEnum.PROCESSING.getValue())
                .one();
        QuerySignContractInfo querySignContractInfo = new QuerySignContractInfo();
        querySignContractInfo.setPdfUrl(pdfUrl);
        querySignContractInfo.setImgUrlList(list);
        querySignContractInfo.setEditable(currentTask);
        querySignContractInfo.setNodeUniqueId(taskResultDto.getNodeUniqueId());
        querySignContractInfo.setSealType(processInstanceSignContractUserRecord.getSealType());

        return R.success(querySignContractInfo);
    }

    /**
     *
     * @param signContractDto
     * @return
     */
    @SneakyThrows
    @Transactional
    @Lock4j(name = "signContract", keys = "#p0.mainNodeUniqueId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R<Object> sign(SignContractDto signContractDto) {
        String taskId = signContractDto.getTaskId();
        String pdfUrl = signContractDto.getPdfUrl();

        R<TaskResultDto> taskResultDtoR = taskApi.queryTask(taskId, UserUtil.getCurrentUserId(), TenantUtil.get());
        if (!taskResultDtoR.isOk()) {
            return R.fail(taskResultDtoR.getMsg());
        }
        TaskResultDto taskResultDto = taskResultDtoR.getData();
        if (!taskResultDto.getCurrentTask().booleanValue()) {
            return R.fail("无权签署");
        }
        ProcessInstanceSignContractNodeFileRecord processInstanceSignContractNodeFileRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeUniqueId, taskResultDto.getNodeUniqueId())
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, false)
                .one();
        //查询待签署的合同
        if (!CharSequenceUtil.equals(pdfUrl, processInstanceSignContractNodeFileRecord.getFileUrl())) {
            //文件不一致 说明有人签过了
            return R.fail("当前合同别人已签署 请刷新页面重新签署");
        }

        String flowId = taskResultDto.getFlowId();
        String nodeId = taskResultDto.getNodeId();
        SignContractNode signContractNode = (SignContractNode) paramDataService.getNode(flowId, nodeId).getData();
        Integer sealMethod = signContractNode.getSealMethod();


        int personalSealWidth = 150;
        int personalSealHeight = 70;
        DocumentSignRequest signRequest = new DocumentSignRequest();
        signRequest.setUniqueCode(UUID.randomUUID().toString());


        //找出来人员相关签署信息


        ProcessInstanceSignContractUserRecord processInstanceSignContractUserRecord = processInstanceSignContractUserRecordService.queryChain()
                .eq(ProcessInstanceSignContractUserRecord::getUserId, UserUtil.getCurrentUserId())
                .eq(ProcessInstanceSignContractUserRecord::getTaskId, taskId)
                .eq(ProcessInstanceSignContractUserRecord::getNodeUniqueId, taskResultDto.getNodeUniqueId())
                .eq(ProcessInstanceSignContractUserRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                .eq(ProcessInstanceSignContractUserRecord::getSignResult, SignResultEnum.PROCESSING.getValue())
                .one();
        if (processInstanceSignContractUserRecord == null) {
            return R.fail("未查询到签署信息");
        }

        //最终签署后的pdf
        byte[] finalPdfBytes = null;
        if (sealMethod == SealMethodEnum.KEYWORDS.getValue().intValue()) {
            //关键字盖章

            String config = processInstanceSignContractUserRecord.getConfig();
            SignContractNode.KeywordsConfig keywordsConfig = JsonUtil.parseObject(config, SignContractNode.KeywordsConfig.class);

            //关键字
            signRequest.setSignType(SDKSignTypeEnum.KEYWORDS.getCode());

            byte[] signFileBytes = HttpUtil.downloadBytes(pdfUrl);

            List<RealPositionProperty> entPositionList = calculatePositionService.getAllPositionByKeyWords(signFileBytes, keywordsConfig.getKeyword(), personalSealWidth, personalSealHeight);

            if (CollUtil.isEmpty(entPositionList)) {
                return R.fail("签署失败！签署关键字在文件中不存在，请准确设置关键字后再签署");
            }


            CertInfoInnerVo certInfo = getCertInfo(keywordsConfig.getSealType(), signContractDto);


            signRequest.setCertPassword(certInfo.getPassword());
            signRequest.setPfx(certInfo.getPfx());
            signRequest.setSignatureFile(Base64.encode(HttpUtil.downloadBytes(certInfo.getImgUrl())));
            signRequest.setDocumentFile(Base64.encode(signFileBytes));
            signRequest.setKeywords(keywordsConfig.getKeyword());
            org.resrun.sdk.vo.base.Result<DocumentSignResponse> signResponse = sdkService.documentSign(signRequest);


            if (signResponse.getCode().equals(APIResultEnum.SUCCESS.getCode())) {
                finalPdfBytes = signResponse.getData().getDocumentFile();

            } else {
                return R.fail(signResponse.getMessage());
            }


        }

        if (sealMethod == SealMethodEnum.COORDINATES.getValue().intValue()) {
            //按照坐标盖章

            String config = processInstanceSignContractUserRecord.getConfig();
            SignContractNode.CoordinatesConfig keywordsConfig = JsonUtil.parseObject(config, SignContractNode.CoordinatesConfig.class);
            String position = keywordsConfig.getPosition();
            List<String> split = CharSequenceUtil.split(position, StringPool.COMMA);

            //关键字
            signRequest.setSignType(SDKSignTypeEnum.POSITION.getCode());

            byte[] signFileBytes = HttpUtil.downloadBytes(pdfUrl);


            CertInfoInnerVo certInfo = getCertInfo(keywordsConfig.getSealType(), signContractDto);


            signRequest.setCertPassword(certInfo.getPassword());
            signRequest.setPfx(certInfo.getPfx());
            signRequest.setSignatureFile(Base64.encode(HttpUtil.downloadBytes(certInfo.getImgUrl())));


            signRequest.setDocumentFile(Base64.encode(signFileBytes));


            PdfInfo pdfInfo = PdfUtil.getPdfInfo(signFileBytes, keywordsConfig.getPage());

            ArrayList<SignLocation> signLocationList = new ArrayList<>();
            SignLocation signLocation = new SignLocation();
            signLocation.setOffsetX(Float.valueOf(split.get(0)));
            signLocation.setOffsetY(Float.valueOf(split.get(1)));
            signLocation.setPage(keywordsConfig.getPage());
            signLocation.setPageHeight(pdfInfo.getPageHeight());
            signLocation.setPageWidth(pdfInfo.getPageWidth());
            signLocation.setSignHeight(Float.valueOf(pdfInfo.getPageWidth() / 6));
            signLocation.setSignWidth(Float.valueOf(pdfInfo.getPageWidth() / 6));
            signLocationList.add(signLocation);
            signRequest.setSignLocationList(signLocationList);
            org.resrun.sdk.vo.base.Result<DocumentSignResponse> signResponse = sdkService.documentSign(signRequest);


            if (signResponse.getCode().equals(APIResultEnum.SUCCESS.getCode())) {
                finalPdfBytes = signResponse.getData().getDocumentFile();

            } else {
                return R.fail("签署失败");
            }


        }

        //最终签完字的 pdf
        String finalPdfUrl = fileService.upload(finalPdfBytes, FileUtil.getName(pdfUrl));


        processInstanceSignContractUserRecord.setSignUrl(finalPdfUrl);
        processInstanceSignContractUserRecord.setSignResult(SignResultEnum.SUCCESS.getValue());
        processInstanceSignContractUserRecordService.updateById(processInstanceSignContractUserRecord);

        //保存签署url
        ProcessInstanceSignContractNodeFileRecord entity = new ProcessInstanceSignContractNodeFileRecord();
        entity.setFlowId(taskResultDto.getFlowId());
        entity.setProcessInstanceId(taskResultDto.getProcessInstanceId());
        entity.setNodeId(taskResultDto.getNodeId());
        entity.setNodeUniqueId(taskResultDto.getNodeUniqueId());
        entity.setFileUrl(finalPdfUrl);
        entity.setFileName(signContractNode.getTemplate().getName());
        processInstanceSignContractNodeFileRecordService.save(entity);
        //完成任务

        TaskParamDto taskParamDto = new TaskParamDto();
        taskParamDto.setTaskId(taskId);
        taskParamDto.setApproveResult(true);
        taskParamDto.setContractUrl(finalPdfUrl);
        taskParamDto.setProcessInstanceId(taskResultDto.getProcessInstanceId());
        return bizTaskApi.completeSignContractTask(taskParamDto);

    }

    private CertInfoInnerVo getCertInfo(String sealType, SignContractDto signContractDto) {
        String certPassword = null;
        String certPfx = null;
        String fileUrl = null;
        if (CharSequenceUtil.equals(sealType, SIGN_CONTRACT_PERSONAL_SEAL_KEY)) {
            //个人签章
            SignPersonalCertInfo signCorpCertInfo = personalCertApi.queryPersonalCertAndWithoutProduceNew(UserUtil.getCurrentUserId());
            certPassword = signCorpCertInfo.getPassword();
            certPfx = signCorpCertInfo.getPfx();
            fileUrl = signContractDto.getPersonalSignUrl();
        } else {
            //企业签章
            //查询企业印章类型

            SignCorpCertInfo signCorpCertInfo = corpCertApi.queryCertInfoBySealType(sealType);
            if (signCorpCertInfo == null) {
                throw new BusinessException("未查询到企业印章");
            }
            certPassword = signCorpCertInfo.getPassword();
            certPfx = signCorpCertInfo.getPfx();
            fileUrl = signCorpCertInfo.getImgUrl();
        }

        CertInfoInnerVo certInfoVo = new CertInfoInnerVo();
        certInfoVo.setPfx(certPfx);
        certInfoVo.setPassword(certPassword);
        certInfoVo.setImgUrl(fileUrl);


        return certInfoVo;
    }
}
