package cc.flyflow.common.dto.third;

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
public class PageResultDto<T>{

    public PageResultDto(Long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    public PageResultDto(Long total, List<T> records, Boolean hasMore) {
        this.total = total;
        this.records = records;
        this.hasMore = hasMore;
    }

    public PageResultDto() {
    }

    private Long total;

    private List<T> records;
    /**
     * 是否还有更多
     */
    private Boolean hasMore;

}
