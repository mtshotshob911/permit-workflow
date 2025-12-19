package za.gov.dedect.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import za.gov.dedect.workflow.audit.AuditorAwareImpl;

import javax.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories("za.gov.dedect.workflow.dao")
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@ComponentScan({"za.gov.dedect.workflow.domain","za.gov.dedect.workflow.dao"})
public class PermitWorkflowDaoConfig {

    @Bean
    public AuditorAware auditorAware() {
        return new AuditorAwareImpl();
    }


    private final EntityManagerFactory entityManager;

    public PermitWorkflowDaoConfig(EntityManagerFactory entityManager) {
        this.entityManager = entityManager;
    }




}
