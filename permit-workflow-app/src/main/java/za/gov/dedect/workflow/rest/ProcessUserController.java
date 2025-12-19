package za.gov.dedect.workflow.rest;

import java.util.List;

import javax.ws.rs.core.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import za.gov.dedect.workflow.dto.ProcessUserDto;
import za.gov.dedect.workflow.rest.config.ApiInfo;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.IdentityService;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

@Api(value = "/processuser", description = "Operations about Process User", basePath = "/staticdata", position = 1)
@RestController
@RequestMapping(value = "/staticdata", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
public class ProcessUserController {

    @Autowired
    private IdentityService service;

    @ApiOperation(value = "Get Process User List")
    @RequestMapping(value = "/processuser", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<ProcessUserDto>> listUsers(@ApiParam(value = "page", required = true)
                                                          @RequestParam(value = "page", defaultValue = "0") Integer page,
                                                          @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return new ResponseEntity<>(service.listUsers(page, size), HttpStatus.OK);
    }

    @ApiOperation(value = "Add Process User")
    @RequestMapping(value = "/processuser/{name:.+}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessUserDto> createUser(
            @PathVariable String name,
            @RequestBody ProcessUserDto inputDto,
            UriComponentsBuilder uriBuilder) {

        ProcessUserDto processUserDto = service.getUserByName(name);

        if (processUserDto == null) {
            return new ResponseEntity<>(service.createUser(inputDto.getEmployer(), name, inputDto.getInternalUser()), RestUtils.Location(uriBuilder, "/staticdata/processuser/{userName}", inputDto.getName()), HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(processUserDto, HttpStatus.OK);
        }
    }

    @ApiOperation(value = "Get Process User By Name")
    @RequestMapping(value = "/processuser/{name:.+}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessUserDto> getProcessUser(@PathVariable String name) {
        ProcessUserDto processUserDto = service.getUserByName(name);
        return (processUserDto != null) ? new ResponseEntity<>(processUserDto, HttpStatus.OK) : new ResponseEntity<ProcessUserDto>(HttpStatus.NOT_FOUND);
    }

    @ApiOperation(value = "Delete Process User By Name")
    @RequestMapping(value = "/processuser/{name:.+}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<String> deleteProcessUser(@PathVariable String name) {
        if (service.getUserByName(name) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        service.deleteProcessUser(name);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
