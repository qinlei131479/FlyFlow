package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.CorpCert;
import cc.flyflow.biz.entity.PersonalCert;
import cc.flyflow.biz.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.biz.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.PdfUtil;
import cc.flyflow.biz.vo.PdfInfo;
import cc.flyflow.biz.vo.contract.inner.CertInfoVo;
import cc.flyflow.biz.vo.contract.request.SignContractDto;
import cc.flyflow.biz.vo.contract.response.QuerySignContractInfo;
import cc.flyflow.common.constants.SealMethodEnum;
import cc.flyflow.common.constants.SignResultEnum;
import cc.flyflow.common.constants.StringPool;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskParamDto;
import cc.flyflow.common.dto.TaskResultDto;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.exception.BusinessException;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.lock.annotation.Lock4j;
import jakarta.annotation.Resource;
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

import static cc.flyflow.biz.entity.table.CorpCertTableDef.CORP_CERT;
import static cc.flyflow.common.constants.FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY;

/**
 * @className: SignContractServiceImpl
 * @author: zhj
 * @date: 2025/9/13 11:39
 * @Version: 1.0
 * @description:
 */
@Component
public class SignContractServiceImpl implements ISignContractService {

    @Resource
    private IProcessInstanceSignContractNodeFileRecordService processInstanceSignContractNodeFileRecordService;

    @Resource
    private IProcessInstanceSignContractUserRecordService processInstanceSignContractUserRecordService;

    @Resource
    private ICorpCertService corpCertService;


    @Resource
    private IPersonalCertService personalCertService;
    @Resource
    private IParamDataService paramDataService;
    @Resource
    private CalculatePositionService calculatePositionService;

    @Resource
    private SDKService sdkService;

    @Resource
    private IFileService fileService;
    @Resource
    private AbstractTaskBaseService signContractTaskServiceImpl;

    /**
     * 查询签署合同的信息
     *
     * @param taskId 任务id
     * @return
     */
    @Override
    public R<QuerySignContractInfo> querySignContractInfo(String taskId) {
        R<TaskResultDto> taskResultDtoR = CoreHttpUtil.queryTask(taskId, UserUtil.getCurrentUserId(), TenantUtil.get());
        if (!taskResultDtoR.isOk()) {
            return R.fail(taskResultDtoR.getMsg());
        }
        TaskResultDto taskResultDto = taskResultDtoR.getData();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if(!currentTask){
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
    @Lock4j(name = "signContract", keys = "#p0.nodeUniqueId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R sign(SignContractDto signContractDto) {
        String taskId = signContractDto.getTaskId();
        String pdfUrl = signContractDto.getPdfUrl();

        R<TaskResultDto> taskResultDtoR = CoreHttpUtil.queryTask(taskId, UserUtil.getCurrentUserId(), TenantUtil.get());
        if (!taskResultDtoR.isOk()) {
            return R.fail(taskResultDtoR.getMsg());
        }
        TaskResultDto taskResultDto = taskResultDtoR.getData();
        if (!taskResultDto.getCurrentTask()) {
            return R.fail("无权签署");
        }

        //查询待签署的合同
        ProcessInstanceSignContractNodeFileRecord processInstanceSignContractNodeFileRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeUniqueId, taskResultDto.getNodeUniqueId())
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, false)
                .one();

        if(!StrUtil.equals(pdfUrl,processInstanceSignContractNodeFileRecord.getFileUrl())){
            //文件不一致 说明有人签过了
            return R.fail("当前合同别人已签署 请刷新页面重新签署");
        }

        String flowId = taskResultDto.getFlowId();
        String nodeId = taskResultDto.getNodeId();
        SignContractNode signContractNode = (SignContractNode) paramDataService.getNode(flowId, nodeId).getData();
        Integer sealMethod = signContractNode.getSealMethod();


        int personalSealWidth = 150;
        int personalSealHeight = 70;
        int entSealWidth = 200 ;
        int entSealHeight = 200 ;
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


            CertInfoVo certInfo = getCertInfo(keywordsConfig.getSealType(), signContractDto);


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
            List<String> split = StrUtil.split(position, StringPool.COMMA);

            //关键字
            signRequest.setSignType(SDKSignTypeEnum.POSITION.getCode());

            byte[] signFileBytes = HttpUtil.downloadBytes(pdfUrl);


            CertInfoVo certInfo = getCertInfo(keywordsConfig.getSealType(), signContractDto);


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
            signLocation.setPageHeight(Float.valueOf(pdfInfo.getPageHeight()));
            signLocation.setPageWidth(Float.valueOf(pdfInfo.getPageWidth()));
            signLocation.setSignHeight(Float.valueOf(pdfInfo.getPageWidth()/6));
            signLocation.setSignWidth(Float.valueOf(pdfInfo.getPageWidth()/6));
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
        String finalPdfUrl = fileService.save(finalPdfBytes, FileUtil.getName(pdfUrl)).getData();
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
        return signContractTaskServiceImpl.completeTask(taskParamDto);

    }

    private CertInfoVo getCertInfo(String sealType,SignContractDto signContractDto) {
        String certPassword = null;
        String certPfx = null;
        String fileUrl = null;
        if(StrUtil.equals(sealType,SIGN_CONTRACT_PERSONAL_SEAL_KEY)){
            //个人签章
            PersonalCert personalCert = personalCertService.queryPersonalCertAndWithoutProduceNew(UserUtil.getCurrentUserId());
            certPassword = personalCert.getCertPassword();
            certPfx = personalCert.getPfx();
            fileUrl = signContractDto.getPersonalSignUrl();
        }else{
            //企业签章
            //查询企业印章类型
            CorpCert corpCert = corpCertService.queryChain()
                    .select(CORP_CERT.ALL_COLUMNS)
                    .eq(CorpCert::getSealType,sealType)
                    .one();
            if (corpCert == null) {
               throw new BusinessException("未查询到企业印章");
            }
            certPassword = corpCert.getCertPassword();
            certPfx = corpCert.getPfx();
            fileUrl = corpCert.getUrl();
        }

        CertInfoVo certInfoVo=new CertInfoVo();
        certInfoVo.setPfx(certPfx);
        certInfoVo.setPassword(certPassword);
        certInfoVo.setImgUrl(fileUrl);


        return certInfoVo;
    }
}
