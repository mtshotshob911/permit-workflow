package za.gov.dedect.workflow.rest;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import za.gov.dedect.workflow.dto.*;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.TransitionService;

import javax.ws.rs.core.MediaType;

import java.util.*;

@RestController
@RequestMapping(value="/runtime", headers =  "Accept=" + MediaType.APPLICATION_JSON)
@Api(value = "runtime", description = "Process engine runtime transition", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 6)
public class TransitionController {

    @Autowired
    private TransitionService transitionService;

    @RequestMapping(value = "/process/{businessKey}/state/{state}", method = RequestMethod.PUT,consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Transition Process Instance.", notes = "Returns the process instance that has been transitioned to the next possible node given the state.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> transitionToNextNode(
            @ApiParam(value = "unique businessKey") @PathVariable String businessKey,
            @ApiParam(value = "current state") @PathVariable String state,
            UriComponentsBuilder uriBuilder) {
        ProcessInstanceDto proc = transitionService.transitionToNextNode(businessKey, state);
        
        Map<String,String> values = new HashMap<>();
        values.put("businessKey", businessKey);
        values.put("state", state);
        return new ResponseEntity<>(proc, RestUtils.Location(uriBuilder, "/runtime/process/{businessKey}/state/{state}", values), HttpStatus.CREATED);
    }
    
    @RequestMapping(value = "/process/{businessKey}/message/{message}", method = RequestMethod.PUT,consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Transition Process Instance.", notes = "Returns the process instance that has been transitioned to the requested message node.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> transitonToMessageNode(
            @ApiParam(value = "unique businessKey") @PathVariable String businessKey,
            @ApiParam(value = "The message node to send to") @PathVariable String message,
            UriComponentsBuilder uriBuilder) {
        ProcessInstanceDto proc = transitionService.transitionToMessageNode(businessKey, message);
        
        Map<String,String> values = new HashMap<>();
        values.put("businessKey", businessKey);
        values.put("message", message);
        return new ResponseEntity<>(proc, RestUtils.Location(uriBuilder, "/runtime/process/{businessKey}/message/{message}",values), HttpStatus.CREATED);
    }
    
    @RequestMapping(value = "/process/{businessKey}/message/{message}", method = RequestMethod.DELETE,consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Transition Process Instance.", notes = "Returns the process instance that has been transitioned to the requested message node.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> transitonFromMessageNode(
            @ApiParam(value = "unique businessKey") @PathVariable String businessKey,
            @ApiParam(value = "The message node to send to") @PathVariable String message,
            UriComponentsBuilder uriBuilder) {
        ProcessInstanceDto proc = transitionService.transitionFromMessageNode(businessKey, message);
        
        Map<String,String> values = new HashMap<>();
        values.put("businessKey", businessKey);
        values.put("message", message);
        return new ResponseEntity<>(proc, RestUtils.Location(uriBuilder, "/runtime/process/{businessKey}/message/{message}",values), HttpStatus.CREATED);
    }

}
