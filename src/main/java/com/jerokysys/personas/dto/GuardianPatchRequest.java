package com.jerokysys.personas.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public class GuardianPatchRequest extends PersonPatchRequest {

    private String relationship;
    private boolean relationshipPresent;

    @Size(max = 50)
    public String getRelationship() {
        return relationship;
    }

    @JsonProperty("relationship")
    public void setRelationship(String relationship) {
        this.relationship = relationship;
        this.relationshipPresent = true;
    }

    @JsonIgnore
    public boolean isRelationshipPresent() {
        return relationshipPresent;
    }

    @JsonIgnore
    public boolean hasChanges() {
        return hasPersonChanges() || relationshipPresent;
    }
}
