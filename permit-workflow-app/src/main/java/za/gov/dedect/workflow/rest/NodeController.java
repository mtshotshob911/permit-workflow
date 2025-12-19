package za.gov.dedect.workflow.rest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import za.gov.dedect.workflow.dto.StateDto;
import za.gov.dedect.workflow.rest.config.ApiInfo;
import za.gov.dedect.workflow.rest.util.RestUtils;
import za.gov.dedect.workflow.service.StaticDataAdministrationService;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

@RestController
@RequestMapping(value = "/staticdata", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
@Api(value = "node", description = "Maintain Nodes", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 3)
public class NodeController {

    @Autowired
    private StaticDataAdministrationService service;

    @ApiOperation(value = "get nodes.", notes = "Returns a paged list of nodes.", response = List.class, position = 1)
    @RequestMapping(value = "/node", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<NodeDto>> listNodes(
            @ApiParam(value = "current page") @RequestParam(value = "page", defaultValue = "0") Integer page,
            @ApiParam(value = "current page size") @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return new ResponseEntity<>(service.findAllNodes(page, size), HttpStatus.OK);
    }

    @RequestMapping(value = "/node/{nodeName:.+}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "get node.", notes = "Returns a node with the specified name or 404.", response = NodeDto.class, position = 2)
    public ResponseEntity<NodeDto> findNodeByName(
            @ApiParam(value = "node name") @PathVariable(value = "nodeName") String nodeName) {
        NodeDto dto = service.findNodeByName(nodeName);
        return (dto != null) ? new ResponseEntity<>(dto, HttpStatus.OK) : new ResponseEntity<NodeDto>(HttpStatus.NOT_FOUND);
    }

    @ApiOperation(value = "save node.", notes = "Returns the created or updated node.", response = NodeDto.class, position = 3)
    @RequestMapping(value = "/node/{nodeName:.+}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<NodeDto> saveNode(
            @ApiParam(value = "node name") @PathVariable String nodeName,
            @RequestBody NodeDto dto, UriComponentsBuilder uriBuilder) {
        return saveNode(dto.getGroup(), nodeName, dto, uriBuilder);
    }

    @ApiOperation(value = "save node given nodegroup.", notes = "Returns the created or updated node.", response = NodeDto.class, position = 4)
    @RequestMapping(value = "/nodegroup/{groupname:.+}/node/{nodename:.+}", method = RequestMethod.PUT, consumes = {MediaType.APPLICATION_JSON}, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<NodeDto> saveNode(
            @ApiParam(value = "group name") @PathVariable String groupname,
            @ApiParam(value = "node name") @PathVariable String nodename,
            @RequestBody NodeDto dto, UriComponentsBuilder uriBuilder) {
        if (service.findNodeGroupByName(groupname) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        NodeDto node = service.findNodeByGroupAndNodeName(groupname, nodename);
        if (node == null) {
            Map<String, String> values = new HashMap<String, String>();
            values.put("groupname", groupname);
            values.put("nodename", nodename);
            return new ResponseEntity<>(service.addNodeToGroup(groupname, dto.getRole(), nodename, dto.getDescription()), RestUtils.Location(uriBuilder, "/nodegroup/{groupname}/node/{nodename}", values), HttpStatus.CREATED);
        } else {
            node.setName(nodename);
            node.setDescription(dto.getDescription());
            return new ResponseEntity<>(service.updateNodeDescription(node), HttpStatus.OK);
        }
    }

    @ApiOperation(value = "delete node.", notes = "Returns a 200 after successful delete or 404.", response = Void.class, position = 5)
    @RequestMapping(value = "/node/{nodeName:.+}", method = RequestMethod.DELETE, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<Void> deleteNode(@ApiParam(value = "node name") @PathVariable String nodeName) {
        if (service.findNodeByName(nodeName) == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        service.deleteNode(nodeName);
        return new ResponseEntity<>(HttpStatus.MOVED_PERMANENTLY);
    }

    @ApiOperation(value = "get node state.", notes = "Returns a list of all state linked to the node.", response = List.class, position = 5)
    @RequestMapping(value = "/node/{node:.+}/state", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    public ResponseEntity<List<StateDto>> listStates(@ApiParam(value = "node name") @PathVariable String node) {
        return new ResponseEntity<>(service.getNodeStates(node), HttpStatus.OK);
    }

}
