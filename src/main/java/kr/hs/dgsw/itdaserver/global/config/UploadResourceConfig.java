package kr.hs.dgsw.itdaserver.global.config;

import kr.hs.dgsw.itdaserver.domain.crud.service.ReportImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class UploadResourceConfig implements WebMvcConfigurer {

    private final ReportImageStorage reportImageStorage;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = reportImageStorage.getUploadDir().toUri().toString();
        registry.addResourceHandler(ReportImageStorage.URL_PREFIX + "**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/");
    }
}
