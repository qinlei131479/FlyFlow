package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceUserCopy;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceCopyVo;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

public interface IProcessInstanceUserCopyService extends IService<ProcessInstanceUserCopy> {


    /**
     * 查询抄送给我的(根据实例id去重)
     *
     * @param pageDto
     * @return
     */
    R<PageResultDto<ProcessInstanceCopyVo>> queryMineCCProcessInstance(ProcessDataQueryVO pageDto);

}
