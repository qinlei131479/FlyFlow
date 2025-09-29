package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum ApproveAttachmentTypeEnum implements IBaseEnum<String> {


    IMAGE("image", "图片"),
    SIGN_IMAGE("sign", "签名图片"),
    FILE("file", "文件"),
    CONTRACT("contract", "合同"),


    ;


    private String value;

    private String label;


}
