package com.pvt.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.pvt.entity.Challenge.ChallengeStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@JsonInclude(Include.NON_NULL)
public class ChallengeDTO {
    
    private String name;
    private String description;
    private String challengerName;
    private String challengedName;

    @Enumerated(EnumType.STRING)
    private ChallengeStatus status;

    public ChallengeDTO(String name, String description, String challengerName, String challengedName, ChallengeStatus status) {
        this.name = name;
        this.description = description;
        this.challengerName = challengerName;
        this.challengedName = challengedName;
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getChallengerName() {
        return challengerName;
    }

    public void setChallengerName(String challengerName) {
        this.challengerName = challengerName;
    }

    public String getChallengedName() {
        return challengedName;
    }

    public void setChallengedName(String challengedName) {
        this.challengedName = challengedName;
    }

    public ChallengeStatus getStatus() {
        return status;
    }

    public void setStatus(ChallengeStatus status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
