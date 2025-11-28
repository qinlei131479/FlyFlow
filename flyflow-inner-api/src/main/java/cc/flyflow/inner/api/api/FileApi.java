package cc.flyflow.inner.api.api;

/**
 * @className: FileApi
 * @author: xiaoge
 * @date: 2025/9/25 14:21
 * @Version: 1.0
 * @description:
 */
public interface FileApi {
    /**
     * 上传文件
     *
     * @param bytes
     * @param fileName
     * @return
     */
    String upload(byte[] bytes, String fileName);

    /**
     * 生成名字头像 返回url地址
     *
     * @param name 名字
     * @return
     */
    String generateUserNameAvatar(String name);

    /**
     * 获取文件字节流
     * @param key
     * @return
     */
    byte[] getFile(String key);
    byte[] getFile(String key,String s);
}
