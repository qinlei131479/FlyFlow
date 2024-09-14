package cc.flyflow.biz.vo.pdfbox;

import lombok.Data;

@Data
public class SignatureAppearance {

    private String reason;
    private String contact;
    private String location;

    private boolean visibleSignature = true;

}
