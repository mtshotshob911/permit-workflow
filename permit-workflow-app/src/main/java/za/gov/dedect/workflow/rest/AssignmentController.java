package za.gov.dedect.workflow.rest;

import com.wordnik.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import za.gov.dedect.workflow.dto.ProcessInstanceDto;
import za.gov.dedect.workflow.service.AssignmentService;

import javax.ws.rs.core.MediaType;
import java.util.List;

@RestController
@RequestMapping(value="/runtime", headers =  "Accept=" + MediaType.APPLICATION_JSON)
@Api(value = "runtime", description = "Permit workflow assignments", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 7)
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @RequestMapping(value = "/process/{businessKey}/assign/{assignee:.+}", method = RequestMethod.PUT, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessInstanceDto> assignActivity(@PathVariable String businessKey, @PathVariable String assignee) {
        return new ResponseEntity<>(assignmentService.assign(businessKey, assignee), HttpStatus.OK);
    }

    @RequestMapping(value = "/unassign/{businessKey}", method = RequestMethod.PUT, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<ProcessInstanceDto> unassignActivity(@PathVariable String businessKey) {
        return new ResponseEntity<>(assignmentService.unassign(businessKey), HttpStatus.OK);
    }

    @RequestMapping(value = "/unassign/{nodeName}/node?minutes={minutes}", method = RequestMethod.PUT, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<ProcessInstanceDto>> unassignByNode(@PathVariable String nodeName, @PathVariable Integer minutes) {
        return new ResponseEntity<>(assignmentService.unassignAtNodeByAge(nodeName, minutes), HttpStatus.OK);
    }

}
