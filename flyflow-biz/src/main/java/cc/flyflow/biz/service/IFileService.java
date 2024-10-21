package cc.flyflow.biz.service;

import cc.flyflow.common.dto.R;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
public interface IFileService {
    /**
     * 保存文件
     *
     * @param fileName
     * @return
     */
    R<String> save(byte[] data, String fileName);



    /**
     * 生成名字头像 返回url地址
     * @param name 名字
     * @return
     */
    R<String> generateUserNameAvatar(String name);
}
