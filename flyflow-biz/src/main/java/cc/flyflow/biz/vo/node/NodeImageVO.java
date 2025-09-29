package cc.flyflow.biz.vo.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-08-10 17:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NodeImageVO {

    private List<Node> nodes;
    private List<Edge> edges;

    private Map<String, Integer> nodeStatuMap;
    private cc.flyflow.outer.api.dto.flow.node.Node node;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Node {
        private Integer x;
        private Integer y;

        private Integer width = 100;
        private Integer height = 50;

        private String id;

        private String text;
        private String type;

        private Object properties;


        //矩形坐标
        private double x1;
        private double y1;

        private double x2;
        private double y2;

        private double x3;
        private double y3;

        private double x4;
        private double y4;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Edge {


        private String sourceNodeId;
        private String targetNodeId;

        private String type = "polyline";

        private String text;

        private Object properties;
        private List<EdgePoint> pointsList;
    }

    @Data
    public static class EdgePoint {
        private Integer x;
        private Integer y;
        private String id;
    }

}
