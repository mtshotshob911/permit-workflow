package za.gov.dedect.workflow.rest;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.EnquiryService;
import za.gov.dedect.workflow.service.RuntimeService;
import za.gov.dedect.workflow.service.exception.ServiceException;

import javax.ws.rs.core.MediaType;

@RestController
@RequestMapping(value="/runtime", headers =  "Accept=" + MediaType.APPLICATION_JSON)
@Api(value = "runtime", description = "Process engine runtime", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 6)
public class RuntimeController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private EnquiryService enquiryService;

    @RequestMapping(value = "/process/{businessKey}", method = RequestMethod.POST, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Create process instances.", notes = "Returns the newly created process instance for the businessKey.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> startProcess(
            @ApiParam(value = "a unique businessKey") @PathVariable String businessKey,
            @ApiParam(value = "the process group name") @RequestParam(required = true) String name,
            @ApiParam(value = "the employer") @RequestParam(required = true) String employer,
            UriComponentsBuilder uriBuilder) {
        
        ProcessInstanceDto processInstanceDto = enquiryService.findProcessInstanceByKey(businessKey);
        
        if(processInstanceDto != null){
            throw new ServiceException(String.format("process with business key '%s' already exists", businessKey));
        }
        
        ProcessInstanceDto proc = runtimeService.startProcess(employer, businessKey, name);
        return new ResponseEntity<>(proc, RestUtils.Location(uriBuilder, "/runtime/process/{businessKey}", businessKey), HttpStatus.CREATED);

    }
    
    @RequestMapping(value = "/process/{businessKey}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Delete process instance.", notes = "Returns the deleted process instance for the businessKey.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> deleteProcess(@ApiParam(value = "unique businessKey") @PathVariable String businessKey) {
        ProcessInstanceDto processInstanceDto = runtimeService.deleteProcessInstance(businessKey);
        return (processInstanceDto != null) ? new ResponseEntity<>(processInstanceDto, HttpStatus.OK) : new ResponseEntity<ProcessInstanceDto>(HttpStatus.NOT_FOUND);
    }
}
