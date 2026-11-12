package com.jerokysys.personas.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StudentPatchRequest extends PersonPatchRequest {

    private LocalDate birthDate;
    private Long guardianId;
    private boolean birthDatePresent;
    private boolean guardianIdPresent;

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @JsonProperty("birthDate")
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
        this.birthDatePresent = true;
    }

    @JsonIgnore
    public boolean isBirthDatePresent() {
        return birthDatePresent;
    }

    public Long getGuardianId() {
        return guardianId;
    }

    @JsonProperty("guardianId")
    public void setGuardianId(Long guardianId) {
        this.guardianId = guardianId;
        this.guardianIdPresent = true;
    }

    @JsonIgnore
    public boolean isGuardianIdPresent() {
        return guardianIdPresent;
    }

    @JsonIgnore
    public boolean hasChanges() {
        return hasPersonChanges() || birthDatePresent || guardianIdPresent;
    }
}
