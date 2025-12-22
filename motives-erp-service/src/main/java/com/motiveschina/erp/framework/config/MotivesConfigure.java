package com.motiveschina.erp.framework.config;

import cn.hutool.extra.spring.SpringUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.YearMonthDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.YearMonthSerializer;
import com.motiveschina.erp.framework.core.DomainAuditorAware;
import com.motiveschina.erp.framework.core.KryoRedisSerializer;
import com.motiveschina.erp.framework.log.RequestLogInterceptor;
import com.motiveschina.erp.framework.web.DownloadHttpMessageConverter;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Schema;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@PropertySource("classpath:/config/application-core.properties")
@EnableConfigurationProperties(MotivesProperties.class)
@RequiredArgsConstructor
public class MotivesConfigure implements WebMvcConfigurer {

    private final MotivesProperties properties;
    private final RequestLogInterceptor sysLogInterceptor;

    @Bean
    DomainAuditorAware auditorAware() {
        return new DomainAuditorAware();
    }

    @Bean
    ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
            .setAmbiguityIgnored(true)
            .setFieldMatchingEnabled(true)
            .setImplicitMappingEnabled(true)
            .setMethodAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE)
            .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE)
            .setMatchingStrategy(MatchingStrategies.STANDARD)
        ;
        return modelMapper;
    }

    @Bean
    Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        var jsonProps = properties.getJson();

        return builder -> builder

            .serializerByType(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern(jsonProps.getDateFormat())))
            .serializerByType(LocalTime.class, new LocalTimeSerializer(DateTimeFormatter.ofPattern(jsonProps.getTimeFormat())))
            .serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(jsonProps.getDatetimeFormat())))
            .serializerByType(YearMonth.class, new YearMonthSerializer(DateTimeFormatter.ofPattern(jsonProps.getYearMonthFormat())))

            .deserializerByType(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern(jsonProps.getDateFormat())))
            .deserializerByType(LocalTime.class, new LocalTimeDeserializer(DateTimeFormatter.ofPattern(jsonProps.getTimeFormat())))
            .deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(jsonProps.getDatetimeFormat())))
            .deserializerByType(YearMonth.class, new YearMonthDeserializer(DateTimeFormatter.ofPattern(jsonProps.getYearMonthFormat())))

//            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
//            .visibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY)
            .timeZone(jsonProps.getTimeZone())
            .featuresToDisable(
                SerializationFeature.FAIL_ON_EMPTY_BEANS,
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
            )
            .featuresToEnable(
                JsonParser.Feature.ALLOW_SINGLE_QUOTES,
                JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES,
                SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS,
                JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN,
                MapperFeature.SORT_CREATOR_PROPERTIES_FIRST,
                JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(),
                JsonReadFeature.ALLOW_SINGLE_QUOTES.mappedFeature(),
                JsonReadFeature.ALLOW_UNQUOTED_FIELD_NAMES.mappedFeature()
            )
            .modules(
                new Jdk8Module(),
                new JavaTimeModule(),
                new Hibernate6Module().enable(Hibernate6Module.Feature.FORCE_LAZY_LOADING)
            );
    }


    @Bean
    @ConditionalOnBean(ObjectMapper.class)
    ModelResolver modelResolver(ObjectMapper objectMapper) {
        return new ModelResolver(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    HttpMessageConverters messageConverters(ObjectProvider<HttpMessageConverter<?>> converters) {
        return new HttpMessageConverters(converters.orderedStream().collect(Collectors.toList()));
    }

    @Bean
    GroupedOpenApi devApi() {
        return GroupedOpenApi.builder()
            .group("dev-api")
            .displayName("dev")
            .pathsToMatch("/dev.**")
            .build();
    }

    @Bean
    OpenAPI openAPI() {

        SpringDocUtils.getConfig().replaceWithSchema(LocalDate.class, new Schema<LocalDate>()
            .type("string")
            .format(properties.getJson().getTimeFormat())
            .example(LocalDate.of(2024, 1, 1).format(DateTimeFormatter.ofPattern(properties.getJson().getDateFormat()))));

        SpringDocUtils.getConfig().replaceWithSchema(LocalTime.class, new Schema<LocalTime>()
            .type("string")
            .format(properties.getJson().getTimeFormat())
            .example(LocalTime.of(20, 0, 0).format(DateTimeFormatter.ofPattern(properties.getJson().getTimeFormat()))));

        SpringDocUtils.getConfig().replaceWithSchema(LocalDateTime.class, new Schema<LocalDateTime>()
            .type("string")
            .format(properties.getJson().getTimeFormat())
            .example(LocalDateTime.of(2024, 1, 1, 20, 0, 0).format(DateTimeFormatter.ofPattern(properties.getJson().getDatetimeFormat()))));

        SpringDocUtils.getConfig().replaceWithSchema(YearMonth.class, new Schema<YearMonth>()
            .type("string")
            .format(properties.getJson().getTimeFormat())
            .example(YearMonth.of(2024, 1).format(DateTimeFormatter.ofPattern(properties.getJson().getYearMonthFormat()))));

        var openApiProperties = properties.getOpenapi();

        return new OpenAPI()
            .servers(List.of())
            .info(new Info()
                .version(openApiProperties.getVersion())
                .title(openApiProperties.getTitle())
                .description(openApiProperties.getDescription())
                .termsOfService(openApiProperties.getTermsOfService())
                .contact(new Contact()
                    .name(openApiProperties.getContact().getName())
                    .url(openApiProperties.getContact().getUrl())
                    .email(openApiProperties.getContact().getEmail()))
                .license(new License()
                    .name(openApiProperties.getLicense().getName())
                    .url(openApiProperties.getLicense().getUrl()))
            );
    }


    @Bean
    RedisSerializer<Object> kryRedisSerializer() {
        return new KryoRedisSerializer<>();
    }

    @Bean
    RedisCacheConfiguration defaultCacheConfig(RedisSerializer<Object> redisSerializer) {
        Duration duration = Duration.parse("PT8H");
        var prefix = SpringUtil.getApplicationName();
        return RedisCacheConfiguration.defaultCacheConfig()
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(redisSerializer))
            .entryTtl(duration)
            .prefixCacheNameWith(prefix + ":");
    }

    @Bean
    @ConditionalOnBean(RedisConnectionFactory.class)
    CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory, RedisCacheConfiguration defaultCacheConfig) {
        return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(defaultCacheConfig)
            .enableCreateOnMissingCache()
            .transactionAware()
            .build();
    }

    @Bean
    DownloadHttpMessageConverter downloadHttpMessageConverter() {
        return new DownloadHttpMessageConverter();
    }

    @Override
    public void addInterceptors(@Nonnull InterceptorRegistry registry) {
        registry.addInterceptor(sysLogInterceptor);
    }
}
