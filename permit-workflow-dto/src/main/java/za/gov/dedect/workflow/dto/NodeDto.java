package za.gov.dedect.workflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wordnik.swagger.annotations.ApiModel;
import com.wordnik.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeDto implements Serializable {

    private Long id;

    @ApiModelProperty(value = "role", required = true)
    private String role;

    @ApiModelProperty(value = "name", required = true)
    private String name;

    private String description;

    private String group;

    public NodeDto() {
    }

    public NodeDto(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public NodeDto(Long id, String role, String name, String description) {
        this.id = id;
        this.role = role;
        this.name = name;
        this.description = description;
    }

    public NodeDto(Long id, String role, String name, String description, String group) {
        this.id = id;
        this.role = role;
        this.name = name;
        this.description = description;
        this.group = group;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }
    
}
