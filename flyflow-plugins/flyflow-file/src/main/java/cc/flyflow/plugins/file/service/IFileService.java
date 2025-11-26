package cc.flyflow.plugins.file.service;

import cc.flyflow.outer.api.dto.R;

/**
 * @author: xiaoge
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


}
