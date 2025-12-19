package za.gov.dedect.workflow.rest;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.Date;

import javax.ws.rs.core.MediaType;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import za.gov.dedect.workflow.rest.config.ApiInfo;

import com.wordnik.swagger.annotations.Api;
import com.wordnik.swagger.annotations.ApiOperation;
import com.wordnik.swagger.annotations.ApiParam;

@RestController
@RequestMapping(value="/status", headers = "Accept=" + ApiInfo.APPLICATION_JSON_VALUE)
@Api(value = "status", description = "Get Server status", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON, position = 7)
public class StatusController {

    @RequestMapping(value = "/greet/{name}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "the classical Hello World!.", notes = "Returns Hello + 'name'.", response = String.class)
    public ResponseEntity<String> ping(@ApiParam(value = "name") @PathVariable String name) {
        return new ResponseEntity<>("Hello " + name, HttpStatus.OK);
    }
    
    @RequestMapping(value = "/started/{type}", method = RequestMethod.GET, produces = {MediaType.APPLICATION_JSON})
    @ApiOperation(value = "check when the server was started!.", notes = "Returns current time or time when the application server was started.. NOTE: Has nothing to do with when the application was deployed.", response = String.class)
    public ResponseEntity<Date> started(@ApiParam(value = "type of time, server or current") @PathVariable String type) {
        if(type.equals("server")){
            RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
            return new ResponseEntity<>(new Date(System.currentTimeMillis() - runtimeMXBean.getUptime()), HttpStatus.OK);
        }else if(type.equals("current")){
            return new ResponseEntity<>(new Date(), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Date(), HttpStatus.BAD_REQUEST);
    }

}