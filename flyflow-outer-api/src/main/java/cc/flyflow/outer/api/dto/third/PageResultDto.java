package cc.flyflow.outer.api.dto.third;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-09-04 16:37
 */
@Data
@Builder
public class PageResultDto<T> {

    public PageResultDto(Long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    public PageResultDto() {
    }

    private Long total;

    private List<T> records;


}
