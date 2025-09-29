package cc.flyflow.outer.api.dto.third;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 投票结果
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-09-04 16:37
 */
@Data
public class VotePageResultDto<T> extends PageResultDto<T> {

    /**
     * 表头
     */
    private List<Map<String, Object>> tableHeaderList;

}
