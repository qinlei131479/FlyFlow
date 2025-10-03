package cc.flyflow.inner.api.dto.node.config;

import lombok.Data;

import java.util.List;

@Data
public class FormMappingData {
    private String field;
    private String value;

    //现在只有
    private List<FormMappingData> children;
}
