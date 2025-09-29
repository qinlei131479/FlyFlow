package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 页面请求来源
 */
@Getter
@AllArgsConstructor
public enum RequestFromEnum implements IBaseEnum<String>{

    PC("pc","电脑端"),
    H5("h5","H5"),



    ;





    private String value;

    private String label;


}
