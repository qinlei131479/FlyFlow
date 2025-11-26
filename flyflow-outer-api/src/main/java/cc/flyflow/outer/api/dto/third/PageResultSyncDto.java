package cc.flyflow.outer.api.dto.third;

import lombok.Data;

/**
 * @author xiaoge
 * @description
 * @date 2023-09-04 16:37
 */
@Data
public class PageResultSyncDto<T> extends PageResultDto<T> {


    private String cursor;

}
