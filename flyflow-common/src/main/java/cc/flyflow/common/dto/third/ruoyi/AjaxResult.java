package cc.flyflow.common.dto.third.ruoyi;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作消息提醒
 *
 * @author ruoyi
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AjaxResult<T>
{
    private static final long serialVersionUID = 1L;

    private String code;

    private String msg;

    private T data;




}
