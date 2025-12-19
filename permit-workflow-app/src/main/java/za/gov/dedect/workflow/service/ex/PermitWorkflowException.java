package za.gov.dedect.workflow.service.ex;

public class PermitWorkflowException extends RuntimeException {

    public PermitWorkflowException() {
        super();
    }

    public PermitWorkflowException(String message) {
        super(message);
    }

    public PermitWorkflowException(Exception e) {
        super(e);
    }

}
