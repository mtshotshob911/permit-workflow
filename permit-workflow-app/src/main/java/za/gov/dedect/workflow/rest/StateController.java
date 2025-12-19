package za.gov.dedect.workflow.rest;

import javax.ws.rs.core.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import za.gov.dedect.workflow.dto.StateDto;
import za.gov.dedect.workflow.rest.config.ApiInfo;
import za.gov.dedect.workflow.service.StateService;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

@RestController
@RequestMapping(value = "/staticdata", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
@Api(value = "state", description = "Maintain Node states", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 4)
public class StateController {

    @Autowired
    private StateService service;

    @ApiOperation(value = "create new or update existing State.", notes = "Returns the new created or updated State.", response = StateDto.class)
    @RequestMapping(value = "/state/{node}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<StateDto> saveState(@ApiParam(value = "the node of the State belongs to") @PathVariable String node, @RequestBody StateDto dto) {
        dto.setNode(node);
        dto = service.addNodePossibleState(dto);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @ApiOperation(value = "get details for the specified state.", notes = "Returns the existing State or 404.", response = StateDto.class)
    @RequestMapping(value = "/state/{state}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<StateDto> getState(@ApiParam(value = "the name of the State to return") @PathVariable String state) {
        StateDto dto = service.getState(state);
        if(dto != null) {
            return new ResponseEntity<>(dto, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @ApiOperation(value = "delete specified state.", notes = "Deletes the existing State or 404.", response = String.class)
    @RequestMapping(value = "/state/{state}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<String> deleteState(@ApiParam(value = "the name of the State to delete") @PathVariable String state) {
       service.removeNodePossibleState(state);
        return new ResponseEntity<>("", HttpStatus.OK);
    }

}
