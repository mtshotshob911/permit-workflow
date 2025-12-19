package za.gov.dedect.workflow.rest.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class PermitWorkflowObjectMapper extends ObjectMapper {

    public PermitWorkflowObjectMapper() {
        super();
        configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        //setDateFormat(new ISO8601DateFormat());
    }

}
