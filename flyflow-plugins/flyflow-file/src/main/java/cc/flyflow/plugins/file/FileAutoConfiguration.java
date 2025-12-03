package cc.flyflow.plugins.file;

import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.plugins.file.service.impl.FileServiceImpl;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @className: FileAutoConfiguration
 * @author: xiaoge
 * @date: 2025/11/21 16:15
 * @Version: 1.0
 * @description:
 */
@Configuration("flyflowFileAutoConfiguration")
public class FileAutoConfiguration {


    @Bean(value = "flyflowFileApi")
    public FileApi createFileApi(FileStorageService fileStorageService) {
        FileServiceImpl fileService = new FileServiceImpl();
        fileService.setFileStorageService(fileStorageService);
        return fileService;
    }

}
