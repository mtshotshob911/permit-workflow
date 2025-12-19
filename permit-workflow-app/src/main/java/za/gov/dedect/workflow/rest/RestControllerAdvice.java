package za.gov.dedect.workflow.rest;

import org.hibernate.exception.GenericJDBCException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import za.gov.dedect.workflow.service.exception.ServiceException;

import javax.persistence.PersistenceException;

@ControllerAdvice
public class RestControllerAdvice {

    @ResponseBody
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({OnBehalfOfAuthenticationException.class})
    public String exception(Exception e) {
        return String.format("RequestNotAuthorized: '%s'", e.getMessage());
    }
    
    @ResponseBody
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ExceptionHandler({IllegalArgumentException.class, ServiceException.class})
    public String exceptionIllegalArgumentException(Exception e) {
        return String.format("BadRequest: '%s'", e.getMessage());
    }

    
    @ResponseBody
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({AccessDeniedException.class})
    public String exceptionAccessDeniedException(AccessDeniedException e) {
        return String.format("AccessDenied: '%s'", e.getMessage());
    }

    @ResponseBody
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler({PersistenceException.class, GenericJDBCException.class})
    public String exceptionPersistenceException(AccessDeniedException e) {
        return String.format("DatabaseError: '%s'", e.getMessage());
    }

}
