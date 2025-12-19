package za.gov.dedect.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@RestController
@SpringBootApplication(scanBasePackages="za.gov.dedect.workflow")
public class PermitWorkflowApplication  {
	private static final Logger LOGGER = LoggerFactory.getLogger(PermitWorkflowApplication.class);


	public static void main(String[] args) {
		System.setProperty("server.servlet.context-path", "/process-engine-rest");
		SpringApplication.run(PermitWorkflowApplication.class, args);
	}

}
