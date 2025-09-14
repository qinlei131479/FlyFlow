package cc.flyflow.common.constants;

import lombok.Getter;

/**
 * 印章类型
 *
 */
public enum SealTypeEnum implements IBaseEnum<Integer> {

    OFFICIAL_SEAL(1, "公章"),
    LEGAL_REPRESENTATIVE_SEAL (2, "法人章"),
    FINANCIAL_SEAL (3, "财务章"),
    CONTRACT_SEAL (4, "合同章"),
    OTHER_OFFICIAL_SEAL (5, "其他公章"),
    PERSONAL_SEAL (6, "个人签名"),
    ;

    @Getter
    private Integer value;

    @Getter
    private String label;

    SealTypeEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
