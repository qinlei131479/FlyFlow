package cc.flyflow.biz.service;

import com.mybatisflex.core.service.IService;
import cc.flyflow.biz.entity.ProcessInstanceUserCopy;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.outer.api.dto.R;

public interface IProcessInstanceUserCopyService extends IService<ProcessInstanceUserCopy> {


    /**
     * 查询抄送给我的(根据实例id去重)
     * @param pageDto
     * @return
     */
    R queryMineCCProcessInstance(ProcessDataQueryVO pageDto);

}
