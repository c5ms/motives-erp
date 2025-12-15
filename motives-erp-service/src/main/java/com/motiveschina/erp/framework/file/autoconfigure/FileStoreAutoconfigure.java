package com.motiveschina.erp.framework.file.autoconfigure;

import com.motiveschina.erp.framework.file.FileStore;
import com.motiveschina.erp.framework.file.LocalFileStore;
import lombok.RequiredArgsConstructor;
import org.apache.commons.vfs2.FileSystemOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(FileStoreProperties.class)
public class FileStoreAutoconfigure {

	@Bean
	@ConditionalOnMissingBean
	public LocalFileStore localFileStore(FileStoreProperties properties) {
		return new LocalFileStore(properties.getRoot());
	}





}
