package za.gov.dedect.workflow.rest;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;
import java.util.List;
import javax.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import za.gov.dedect.workflow.dto.ProcessRoleDto;
import za.gov.dedect.workflow.rest.config.ApiInfo;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.IdentityService;
import za.gov.dedect.workflow.service.exception.ServiceException;

@Api(value = "/processrole", description = "Operations about Process Role", basePath = "/staticdata", position = 1)
@RestController
@RequestMapping(value = "/staticdata", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
public class ProcessRoleController {

    @Autowired
    private IdentityService identityServiceservice;

    @ApiOperation(value = "Get Process Role List")
    @RequestMapping(value = "/processrole", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<ProcessRoleDto>> listRoles(@ApiParam(value = "page", required = true)
        @RequestParam(value = "page", defaultValue = "0") Integer page,
        @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return new ResponseEntity<>(identityServiceservice.listRoles(page, size), HttpStatus.OK);
    }

    @ApiOperation(value = "Import LDAP Process Role")
    @RequestMapping(value = "/processrole/{roleName:.+}", method = RequestMethod.PUT, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessRoleDto> createRole(
        @PathVariable String roleName,
        @RequestBody ProcessRoleDto inputDto,
        UriComponentsBuilder uriBuilder) {

        ProcessRoleDto processRoleDto = identityServiceservice.getRoleByName(roleName);

        if (processRoleDto == null) {
            return new ResponseEntity<>(identityServiceservice.createRole(roleName, inputDto.getDescription()), RestUtils.Location(uriBuilder, "/staticdata/processrole/{roleName}", inputDto.getName()), HttpStatus.CREATED);
        } else {
            processRoleDto.setDescription(inputDto.getDescription());
            return new ResponseEntity<>(identityServiceservice.updateRoleDescription(processRoleDto), HttpStatus.OK);
        }
    }

    @ApiOperation(value = "Get Process Role By Name")
    @RequestMapping(value = "/processrole/{name:.+}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessRoleDto> getProcessRole(@PathVariable String name) {
        ProcessRoleDto processRoleDto = identityServiceservice.getRoleByName(name);
        return (processRoleDto != null) ? new ResponseEntity<>(processRoleDto, HttpStatus.OK) : new ResponseEntity<ProcessRoleDto>(HttpStatus.NOT_FOUND);
    }

    @ApiOperation(value = "Delete Process Role By Name")
    @RequestMapping(value = "/processrole/{roleName:.+}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<String> deleteprocessrole(@PathVariable String roleName) {
        if (identityServiceservice.getRoleByName(roleName) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        identityServiceservice.deleteProcessRole(roleName);
        return new ResponseEntity<>(HttpStatus.MOVED_PERMANENTLY);
    }

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<String> generalError(Exception e) {
        return new ResponseEntity<String>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

}
