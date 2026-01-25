package cc.flyflow.outer.api.dto.processinstance;

import cc.flyflow.outer.api.dto.PageQueryDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

/**
 * 远程任务查询任务列表
 * @author xiaoge
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "远程任务查询任务列表")
@Data
public class QueryTodoTaskListParamByRemote extends PageQueryDto {



}
