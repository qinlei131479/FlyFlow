package cc.flyflow.common.dto.third;

import lombok.Data;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-09-04 16:37
 */
@Data
public class PageResultSyncDto<T> extends PageResultDto<T>{


    private String cursor;

}
