package za.gov.dedect.workflow.rest;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.gov.dedect.workflow.dto.*;
import za.gov.dedect.workflow.service.EnquiryService;

import javax.ws.rs.core.MediaType;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(value="/runtime", headers =  "Accept=" + MediaType.APPLICATION_JSON)
@Api(value = "runtime", description = "Process engine runtime enquiry", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 6)
public class EnquiryController {

    @Autowired
    private EnquiryService enquiryService;

    @RequestMapping(value = "/process", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get process instances.", notes = "Returns a list of paged list of running process instances.", response = List.class)
    public ResponseEntity<List<ProcessInstanceDto>> listProcessInstances(
            @ApiParam(value = "current page") @RequestParam(value="page",defaultValue="0") Integer page,
            @ApiParam(value = "page size") @RequestParam(value="size",defaultValue="10") Integer size) {
        return new ResponseEntity<>(enquiryService.findAllProcessInstance(page,size), HttpStatus.OK);
    }
    
    @RequestMapping(value = "/process/{businessKey}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get process instance.", notes = "Returns existing process instance for the businessKey.", response = ProcessInstanceDto.class)
    public ResponseEntity<ProcessInstanceDto> getProcess(@ApiParam(value = "unique businessKey") @PathVariable String businessKey) {
        ProcessInstanceDto processInstanceDto = enquiryService.findProcessInstanceByKey(businessKey);
        return (processInstanceDto != null) ? new ResponseEntity<>(processInstanceDto, HttpStatus.OK) : new ResponseEntity<ProcessInstanceDto>(HttpStatus.NOT_FOUND);
    }

    @RequestMapping(value = "/activity", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<ActivityDto>> getActivities(
            @RequestParam(value="page",defaultValue="0") Integer page, 
            @RequestParam(value="size",defaultValue="10") Integer size) {
        return new ResponseEntity<>(enquiryService.findAllActivity(page, size), HttpStatus.OK);
    }
    
    @RequestMapping(value = "/process/{businessKey}/activity", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<ActivityDto>> getProcessActivities(
            @PathVariable String businessKey,
            @RequestParam(value="page",defaultValue="0") Integer page, 
            @RequestParam(value="size",defaultValue="100") Integer size) {
        return new ResponseEntity<>(enquiryService.findActivityByBusinessKey(businessKey, page, size), HttpStatus.OK);
    }

    @RequestMapping(value = "/process/{businessKey}/transition", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "List possible transitions.", notes = "Returns a list of all transitions currently possible for the businessKey.", response = NodeTransitionDto.class)
    public ResponseEntity<List<NodeTransitionDto>> listPossibleTransitions(
            @ApiParam(value = "unique businessKey") @PathVariable String businessKey) {
        return new ResponseEntity<>(enquiryService.findPossibleNodeTransitions(businessKey), HttpStatus.OK);
    }
    
    @RequestMapping(value = "/role/{role:.+}/instance", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance available for specified role", notes = "Returns a paged list of unassigned process instances that can be action by the specified role.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByRoleAndEmployer(
            @ApiParam(value = "process role") @PathVariable String role,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByRoleAndEmployer(role, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }


    @RequestMapping(value = "/type/{type:.+}/role/{role:.+}/instance", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance available for specified role and case type", notes = "Returns a paged list of unassigned process instances that can be action by the specified role.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByRoleEmployerCaseType(
            @ApiParam(value = "process role") @PathVariable String role,
            @ApiParam(value = "process case type") @PathVariable String type,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByRoleEmployerCaseType(role,type, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }

    @RequestMapping(value = "/role/{role:.+}/instance/bpa", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get All BPA process instances for GPAA Review Role", notes = "Returns a paged list of unassigned BPA related process instances that can be action by the specified GPAA Reviewer role.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByRoleAndBpaSates(
            @ApiParam(value = "process role") @PathVariable String role,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByRoleAndStates(role, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }



    @RequestMapping(value = "/role/{role:.+}/instance/count/inbox", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Count inbox Process Instance available for specified role and caseType", notes = "Returns list total process instances per exit type.", response = ProcessInstanceInboxTotalDto.class)
    public ResponseEntity<List<ProcessInstanceInboxTotalDto>> countInboxProcessInstanceByRoleAndCaseType(
            @ApiParam(value = "process role") @PathVariable String role) {
        List<ProcessInstanceInboxTotalDto> processInstanceInboxTotalDtos = enquiryService.getProcessInstanceInboxTotal(role);

        return new ResponseEntity<>(processInstanceInboxTotalDtos, HttpStatus.OK);
    }



    @RequestMapping(value = "/role/{role:.+}/instance/count", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Count Process Instance available for specified role", notes = "Returns a paged total count of all unassigned process instances that can be action by the specified role.", response = Integer.class)
    public ResponseEntity<Integer> countProcessInstanceByRole(
            @ApiParam(value = "process role") @PathVariable String role) {
        Integer count = enquiryService.countProcessInstanceByRole(role);

        return new ResponseEntity<>(count, HttpStatus.OK);
    }
    
    @RequestMapping(value = "/role/{role:.+}/instance/count/verify", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Count Process Instance available for specified role", notes = "Returns a paged total count of all (assigned and unassigned) process instances that can be action by the specified role.", response = Integer.class)
    public ResponseEntity<Integer> countProcessInstanceByRoleVerify(
            @ApiParam(value = "process role") @PathVariable String role) {
        Integer count = enquiryService.countProcessInstanceByRoleAndBusinessUnitVerify(role);

        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @RequestMapping(value = "/role/{role:.+}/employer/instance/count", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Count Process Instance available for specified role and employer in", notes = "Returns a paged total count of all unassigned process instances that can be action by the specified role and employers in.", response = Integer.class)
    public ResponseEntity<Integer> countProcessInstanceByRoleAndEmployerIn(
            @ApiParam(value = "process role") @PathVariable String role) {
        Integer count = enquiryService.countProcessInstanceByRoleAndEmployerIn(role);

        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @RequestMapping(value = "/role/{role:.+}/instance/all", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance available for specified role", notes = "Returns a paged list of all (assigned and unassigned) process instances that can be action by the specified role.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getAllProcessInstanceByRole(
            @ApiParam(value = "process role") @PathVariable String role,

            @RequestParam(value="page",defaultValue="0") Integer page,
            @RequestParam(value="size",defaultValue="10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findAllProcessInstanceByRole(role, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }
    
    @RequestMapping(value = "/node/{node:.+}/instance", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance available for specified node", notes = "Returns a list of process instances that belong to the specified node at the point in time.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByNode(
            @ApiParam(value = "process node") @PathVariable String node) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByNode(node);
        
        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }

    @RequestMapping(value = "/user/{user:.+}/instance", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance assigned to the specified user", notes = "Returns a paged list of process instances that are being actioned by specified user.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByUser(
            @ApiParam(value = "process user") @PathVariable String user,
            @RequestParam(value="page",defaultValue="0") Integer page,
            @RequestParam(value="size",defaultValue="10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByUser(user, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }

    @RequestMapping(value = "/search/{username:.+}/instance/{filterType}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Search Process Instance available for specified user", notes = "Returns a paged list of unassigned process instances that can be action by the specified user.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceForAdminUser(
            @ApiParam(value = "admin username") @PathVariable("username") String username,
            @ApiParam(value = "filter type") @PathVariable("filterType") SearchFilterType filterType,
            @RequestParam(value="roles", defaultValue="") String roles,
            @RequestParam(value="businessKey",defaultValue="") String businessKey,
            @RequestParam(value="dateFrom", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromDate,
            @RequestParam(value="dateTo", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date toDate,
            @RequestParam(value="page",defaultValue="0") Integer page,
            @RequestParam(value="size",defaultValue="50") Integer size) {

        SearchFilterDto searchFilterDto = new SearchFilterDto(filterType, username, Arrays.asList(roles.split(",")), businessKey, fromDate, toDate);
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByFilter(searchFilterDto, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }

    @RequestMapping(value = "/list/enquiry/instance", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "Get Process Instance available for specified date between", notes = "Returns a paged list of process instances that are between specified dates.", response = ProcessInstanceDto.class)
    public ResponseEntity<List<ProcessInstanceDto>> getProcessInstanceByDateBetweenAndEmployer(
            @RequestParam(value = "dateFrom", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromDate,
            @RequestParam(value = "dateTo", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date toDate,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        List<ProcessInstanceDto> instanceDtos = enquiryService.findProcessInstanceByDateBetweenAndEmployer(fromDate, toDate, page, size);

        return new ResponseEntity<>(instanceDtos, HttpStatus.OK);
    }

}
