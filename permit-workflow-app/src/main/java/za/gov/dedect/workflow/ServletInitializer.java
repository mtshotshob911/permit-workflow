package za.gov.dedect.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.web.context.ContextLoaderListener;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.DispatcherServlet;
import za.gov.dedect.workflow.rest.auth.SimpleCORSFilter;
import za.gov.dedect.workflow.rest.config.PermitWorkflowWebMvcConfig;

import javax.servlet.*;
import java.util.EnumSet;

public class ServletInitializer extends SpringBootServletInitializer {
	private static final Logger LOG = LoggerFactory.getLogger(ServletInitializer.class);

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(PermitWorkflowApplication.class);
	}

	@Override
	public void onStartup(ServletContext servletContext) throws ServletException {
		//-- Register the Root application context
		AnnotationConfigWebApplicationContext rootContext = new AnnotationConfigWebApplicationContext();
		rootContext.register(PermitWorkflowWebMvcConfig.class);
		rootContext.setDisplayName("Process-Engine-Rest Application");

		//-- Register the Web application context
		AnnotationConfigWebApplicationContext mvcContext = new AnnotationConfigWebApplicationContext();
		mvcContext.register(PermitWorkflowWebMvcConfig.class);

		//-- Context loader listener
		servletContext.addListener(new ContextLoaderListener(rootContext));
		servletContext.setInitParameter("defaultHtmlEscape", "true");

		//-- Register the Spring dispatcher servlet
		ServletRegistration.Dynamic dispatcher = servletContext.addServlet("springServlet", new DispatcherServlet(mvcContext));
		dispatcher.setLoadOnStartup(1);
		dispatcher.setAsyncSupported(true);
		dispatcher.addMapping("/");

		//-- Register CharacterEncoding filter
		FilterRegistration.Dynamic characterEncodingFilter = servletContext.addFilter("characterEncodingFilter", new CharacterEncodingFilter());
		characterEncodingFilter.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");
		characterEncodingFilter.setInitParameter("encoding", "UTF-8");
		characterEncodingFilter.setInitParameter("forceEncoding", "true");

		//-- Register SimpleCORSFilter
		FilterRegistration.Dynamic simpleCORSFilter = servletContext.addFilter("simpleCORSFilter", new SimpleCORSFilter());
		simpleCORSFilter.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");

		LOG.info("initialised application");
	}




}
