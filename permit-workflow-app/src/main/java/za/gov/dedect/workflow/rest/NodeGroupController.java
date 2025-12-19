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

import za.gov.dedect.workflow.dto.NodeDto;
import za.gov.dedect.workflow.dto.NodeGroupDto;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.StaticDataAdministrationService;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

@RestController
@RequestMapping(value = "/staticdata", headers = "Accept=" + MediaType.APPLICATION_JSON)
@Api(value = "nodegroup", description = "Maintain Node Groups", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 2)
public class NodeGroupController {

    @Autowired
    private StaticDataAdministrationService service;

    @ApiOperation(value = "create or update node group.", notes = "Returns newly created or updated node group.", response = NodeGroupDto.class, position = 1)
    @RequestMapping(value = "/nodegroup/{groupName}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<NodeGroupDto> saveNodeGroup(@ApiParam(value = "group name") @PathVariable String groupName, @RequestBody NodeGroupDto dto, UriComponentsBuilder uriBuilder) {

        NodeGroupDto nodeGroup = service.findNodeGroupByName(groupName);
        if (nodeGroup == null) {
            return new ResponseEntity<>(service.createNodeGroup(groupName, dto.getDescription()), RestUtils.Location(uriBuilder, "/staticdata/nodegroup/{name}", groupName), HttpStatus.CREATED);
        } else {
            nodeGroup.setDescription(dto.getDescription());
            return new ResponseEntity<>(service.updateNodeGroupDescription(nodeGroup), HttpStatus.OK);
        }
    }

    @RequestMapping(value = "/nodegroup/{name}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "get group by name", notes = "Returns group with specified name or 404.", response = NodeGroupDto.class, position = 2)
    public ResponseEntity<NodeGroupDto> getNodeGroup(@ApiParam(value = "group name") @PathVariable String name) {
        NodeGroupDto nodeGroupDto = service.findNodeGroupByName(name);
        return (nodeGroupDto != null) ? new ResponseEntity<>(nodeGroupDto, HttpStatus.OK) : new ResponseEntity<NodeGroupDto>(HttpStatus.NOT_FOUND);
    }

    @RequestMapping(value = "/nodegroup", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "list all node groups.", notes = "Returns a paged list of node group.", response = List.class, position = 3)
    public ResponseEntity<List<NodeGroupDto>> listNodeGroups(
            @ApiParam(value = "current page") @RequestParam(value = "page", defaultValue = "0") Integer page,
            @ApiParam(value = "current page size") @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return new ResponseEntity<>(service.listNodeGroups(page, size), HttpStatus.OK);
    }

    @RequestMapping(value = "/nodegroup/{name}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "delete specified group", notes = "Returns 200 if deleted or 404 is not found", response = NodeGroupDto.class, position = 4)
    public ResponseEntity<Void> deleteNodeGroup(@ApiParam(value = "group name") @PathVariable String name) {
        if (service.findNodeGroupByName(name) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        service.deleteNodeGroup(name);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "/nodegroup/{groupname}/node", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "get a list of nodes for group", notes = "Returns paged list of nodes with the specified group", response = NodeGroupDto.class, position = 5)
    public ResponseEntity<List<NodeDto>> listNodes(
            @ApiParam(value = "group name") @PathVariable(value = "groupname") String groupname,
            @ApiParam(value = "current page")  @RequestParam(value = "page", defaultValue = "0") Integer page,
            @ApiParam(value = "current page size") @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return new ResponseEntity<>(service.listNodesByGroup(groupname, page, size), HttpStatus.OK);
    }

    @ApiOperation(value = "save start node for group", notes = "Returns the newly set start node.", response = NodeGroupDto.class, position = 6)
    @RequestMapping(value = "/nodegroup/{groupname}/startnode", method = RequestMethod.POST, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<NodeDto> setStartNodeNode(
            @ApiParam(value = "group name") @PathVariable String groupname,
            @RequestBody NodeDto dto) {
        if (service.findNodeGroupByName(groupname) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        NodeDto nodeg = service.saveNodeGroupFirstNode(groupname, dto.getName());
        return new ResponseEntity<>(nodeg, HttpStatus.OK);
    }

    @RequestMapping(value = "/nodegroup/{groupname}/startnode", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "get start node for group", notes = "Returns the start node.", response = NodeGroupDto.class, position = 6)
    public ResponseEntity<NodeDto> getStartNodeNode(
            @ApiParam(value = "group name") @PathVariable(value = "groupname") String groupname) {
        return new ResponseEntity<>(service.getNodeGroupFirstNode(groupname), HttpStatus.OK);
    }

}
