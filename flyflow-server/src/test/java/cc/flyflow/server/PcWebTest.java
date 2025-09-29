package cc.flyflow.server;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Console;
import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/7/26 9:14
 */
public class PcWebTest {

    public static void main(String[] args) {
        //读取前端项目 将绝对路径改成相对路径

        //前端项目目录
        String projectPath = "E:\\h5\\flyflow-pro-vue3-ant-design";

        List<File> fileList = FileUtil.loopFiles(projectPath);

        Console.log("总文件数量：{}", fileList.size());

        //判断vue里的文件是有绝对路径
        for (File file : fileList) {
            String name = file.getName();
            if (StrUtil.endWith(name, ".vue")) {
                String s = FileUtil.readString(file, "UTF-8");
                if (StrUtil.containsAny(s, "@/")) {
                    Console.log("文件：{}", file.getAbsolutePath());
                    List<String> resultFindAll = ReUtil.findAll("@/[^\"']+", s, 0, new ArrayList<String>());
                    List<String> list = resultFindAll.stream().filter(w -> StrUtil.startWith(w, "@/views/flyflow")).collect(Collectors.toList());
                    System.out.println(JSON.toJSONString(list));
                }
            }
        }

    }
}
