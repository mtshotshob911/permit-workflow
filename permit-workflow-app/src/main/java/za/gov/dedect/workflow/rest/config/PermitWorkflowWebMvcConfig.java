package za.gov.dedect.workflow.rest.config;

import com.mangofactory.swagger.models.dto.ApiInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.*;

import java.util.List;

@Configuration
@Import(PermitWorkflowServicesConfig.class)
@EnableWebMvc
public class PermitWorkflowWebMvcConfig implements WebMvcConfigurer{


//    @Autowired
//    private SpringSwaggerConfig springSwaggerConfig;

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.defaultContentType(MediaType.APPLICATION_JSON);
    }



    @Override
    public void configureMessageConverters(final List<HttpMessageConverter<?>> converters) {
        converters.add(0, jsonConverter());
    }

    @Bean
    @Description("Configure JSON Message converter")
    public MappingJackson2HttpMessageConverter jsonConverter() {
        final MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(new PermitWorkflowObjectMapper());
        return converter;
    }

    @Bean
    @Description("Spring message resolver")
    public ResourceBundleMessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }

//    @Bean
//    public SwaggerSpringMvcPlugin groupOnePlugin() {
//        return new SwaggerSpringMvcPlugin(springSwaggerConfig)
//            .apiInfo(apiInfo())
//            .swaggerGroup("api")
//            .apiVersion("v1");
//    }

    private ApiInfo apiInfo() {
        return new ApiInfo(
            "Permit Workflow API",
            "REST API used to manage the process engine configuration and the runtime process instances.",
            "https://www.dedect.gov.za/terms-of-use",
            "application-support@gpaa.gov.za",
            "https://www.dedect.gov.za/licence",
            "https://www.dedect.gov.za/licence");
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

}
