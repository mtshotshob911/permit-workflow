package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;
import com.wordnik.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeTransitionDto implements Serializable {

    private Long id;

    @ApiModelProperty(value = "currentNode", required = true)
    private String currentNode;

    @ApiModelProperty(value = "state", required = true)
    private String state;

    @ApiModelProperty(value = "nextNode", required = true)
    private String nextNode;

    public NodeTransitionDto(){
        super();
    }

    public NodeTransitionDto(String currentNode, String state, String nextNode) {
        this();
        setCurrentNode(currentNode);
        setState(state);
        setNextNode(nextNode);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCurrentNode() {
        return currentNode;
    }

    public void setCurrentNode(String currentNode) {
        this.currentNode = currentNode;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getNextNode() {
        return nextNode;
    }

    public void setNextNode(String nextNode) {
        this.nextNode = nextNode;
    }
    
}
