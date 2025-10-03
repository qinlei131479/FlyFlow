package cc.flyflow.inner.api.dto.node.config;

import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.Data;

import java.util.List;

@Data
public class Nobody {

    private String handler;

    private List<NodeUser> assignedUser;

}
