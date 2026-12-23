package com.pet.config;

import com.pet.interceptor.JwtTokenAdminInterceptor;
import com.pet.interceptor.JwtTokenUserInterceptor;
import com.pet.json.JacksonObjectMapper;
import com.pet.community.utils.LoginInterceptor;
import com.pet.community.utils.RefreshTokenInterceptor;
import com.pet.utils.AvatarStorage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.List;

/**
 * 配置类，注册web层相关组件
 */
@Configuration
@Slf4j
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;
    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;
    @Autowired
    private AvatarStorage avatarStorage;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 注册自定义拦截器
     *
     * @param registry
     */
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");
        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns(
                        "/user/user/login",
                        "/user/user/wxLogin",
                        "/user/dish/**",
                        "/user/setmeal/**",
                        "/user/category/**",
                        "/user/shop/**"
                );

        // 萌宠之家社区功能使用独立的 Redis 登录态，接口统一放在 /pet 下，不与原有点餐/商城 JWT 冲突
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/pet/**")
                .order(1);
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/pet/**")
                .excludePathPatterns(
                        "/pet/user/code",
                        "/pet/user/login",
                        "/pet/shop/**",
                        "/pet/shop-type/**",
                        "/pet/voucher/**",
                        "/pet/upload/**",
                        "/pet/blog/hot",
                        "/pet/blog/*",
                        "/pet/stats/uv/**"
                )
                .order(2);
    }

    /**
     * 通过knife4j生成接口文档
     * @return
     */
    @Bean
    public Docket docket() {
        ApiInfo apiInfo = new ApiInfoBuilder()
                .title("萌宠之家项目接口文档")
                .version("2.0")
                .description("萌宠之家项目接口文档")
                .build();
        Docket docket = new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.pet"))
                .paths(PathSelectors.any())
                .build();
        return docket;
    }

    /**
     * 设置静态资源映射
     * @param registry
     */
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        log.info("头像静态资源目录: {}", avatarStorage.getResourceLocation());
        registry.addResourceHandler("/uploads/avatar/**").addResourceLocations(avatarStorage.getResourceLocation());
    }

    /*
    * 注册自定义消息转换器 扩展spring MvC的消息转换器
    *
    * */

    @Override
    protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {

        //创建一个自定义的消息转换器
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        //设置对象转换器，底层使用Jackson将Java对象转为json
        converter.setObjectMapper(new JacksonObjectMapper());
        //将自定义消息转换器追加到转换器集合中
        converters.add(0, converter);
    }
}
