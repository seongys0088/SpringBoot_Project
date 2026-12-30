package com.springboot.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ResourceConfig implements WebMvcConfigurer {

	@Value("${file.uploadDir}")
	 String fileDir;

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// context-path(/BookMarket)는 이미 요청 경로에서 제외되므로 패턴은 /images/** 로 등록해야
		// 웹 요청 /BookMarket/images/** 와 매칭됨
		registry.addResourceHandler("/images/**")
	    .addResourceLocations("file:///" + fileDir,             // 업로드한 도서 이미지(C:/upload/)
	    		              "classpath:/static/images/")      // 기본 도서 이미지
	    .setCachePeriod(60 * 60 * 24 * 365);  // 접근 파일 캐싱 시간
	}

}
