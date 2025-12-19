package za.gov.dedect.workflow.rest;

import java.util.List;

import javax.ws.rs.core.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import za.gov.dedect.workflow.dto.NodeTransitionDto;
import za.gov.dedect.workflow.rest.config.ApiInfo;
import za.gov.dedect.workflow.service.NodeTransitionService;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;

@RestController
@Api(value = "/transition", description = "Operations about Node transition", position = 5)
@RequestMapping(value = "/staticdata", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
public class NodeTransitionController {

    @Autowired
    private NodeTransitionService service;
    
    @ApiOperation(value = "Transition the process instance to the next possible node Given the state")
    @RequestMapping(value = "/transition/{current}/{state}/{next}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<NodeTransitionDto> saveTransition(@PathVariable String current, @PathVariable String state, @PathVariable String next) {
        NodeTransitionDto dto = service.add(current, state, next);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }
    
    @ApiOperation(value = "All Possible transtions given a Node")
    @RequestMapping(value = "/transition/{node}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<NodeTransitionDto>> getTransitions(@PathVariable String node) {
        return new ResponseEntity<>(service.get(node), HttpStatus.OK);
    }
    
    @ApiOperation(value = "Given a state and Node delete transition")
    @RequestMapping(value = "/transition/{current}/{state}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<String> deleteTransition(@PathVariable String current, @PathVariable String state) {
        service.delete(current, state);
        return new ResponseEntity<>("transition removed", HttpStatus.OK);
    }

}
