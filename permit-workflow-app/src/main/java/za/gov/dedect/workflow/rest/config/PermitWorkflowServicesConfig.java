package za.gov.dedect.workflow.rest.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import za.gov.dedect.workflow.config.PermitWorkflowDaoConfig;

import javax.annotation.PostConstruct;

@Configuration
public class PermitWorkflowServicesConfig {

    private static final Logger LOG = LoggerFactory.getLogger(PermitWorkflowServicesConfig.class);

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String userName;

    @Value("${spring.jpa.database}")
    private String databaseProductName;

    @Value("${spring.jpa.database-platform}")
    private String databaseProductVersion;
    @Autowired
    private Environment env;

    @Autowired
    private PermitWorkflowDaoConfig processEngineDaoConfig;


    @PostConstruct
    protected void systemProperties() {

            LOG.info("============ start system properties ============");
            LOG.info("  properties home : {}", System.getProperty("PCM_HOME"));
            LOG.info("   spring profile : {}", env.getActiveProfiles());
            LOG.info("     database url : {} @ {}", userName, datasourceUrl);
            LOG.info(" database details : {}-{} / {}.{}", databaseProductName, databaseProductVersion);
            LOG.info("============ end system properties ==============");

    }



}
