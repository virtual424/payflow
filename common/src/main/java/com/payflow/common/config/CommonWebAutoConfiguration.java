package com.payflow.common.config;

import com.payflow.common.persistence.AuditorProvider;
import com.payflow.common.web.CorrelationIdFilter;
import com.payflow.common.web.GlobalExceptionHandler;
import com.payflow.common.web.LoggingInterceptor;
import com.payflow.common.web.SecurityExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import({ GlobalExceptionHandler.class, JacksonConfig.class })
public class CommonWebAutoConfiguration implements WebMvcConfigurer {

	@Bean
	FilterRegistrationBean<CorrelationIdFilter> correlationIdFilter() {
		FilterRegistrationBean<CorrelationIdFilter> filter = new FilterRegistrationBean<>(new CorrelationIdFilter());
		filter.setOrder(Ordered.HIGHEST_PRECEDENCE);
		filter.addUrlPatterns("/*");
		return filter;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new LoggingInterceptor()).excludePathPatterns("/actuator/**");
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.springframework.security.access.AccessDeniedException")
	@Import(SecurityExceptionHandler.class)
	static class SecurityErrorsConfiguration {}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.springframework.data.jpa.repository.JpaRepository")
	@EnableJpaAuditing(auditorAwareRef = "payflowAuditor")
	static class JpaAuditingConfiguration {

		@Bean
		AuditorAware<String> payflowAuditor() {
			return AuditorProvider.create();
		}
	}
}
