package com.pvt.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Challenge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private String name; // Challenger vs Challenged

    @Lob
    private String description;

    @OneToOne
    private Team challenger;

    @ManyToOne 
    private Team challenged;

    @Enumerated(EnumType.STRING)
    private ChallengeStatus status;

    public Challenge() {

    }

    public Challenge(String name, String description, Team challenger, Team challenged) {
        this.name = name;
        this.description = description;
        this.challenger = challenger;
        this.challenged = challenged;
        this.status = ChallengeStatus.PENDING;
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

    public Team getChallenger() {
        return challenger;
    }

    public void setChallenger(Team challenger) {
        this.challenger = challenger;
    }

    public Team getChallenged() {
        return challenged;
    }

    public void setChallenged(Team challenged) {
        this.challenged = challenged;
    }

    public ChallengeStatus getStatus() {
        return status;
    }

    public void setStatus(ChallengeStatus status) {
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public enum ChallengeStatus {
        PENDING,
        ACCEPTED,
        COMPLETED
    }
    
}
