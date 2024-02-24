package com.cxygzl.biz.service;

import com.cxygzl.common.dto.R;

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
     * pdf转图片
     *
     * @param url
     * @param page
     * @param count
     * @return
     */
    R<List<String>> pdfToImgList(String url,Integer page,Integer count);
}
