package com.pvt.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private String teamName;
    private double donationGoal;
    private double fundraiserBox;

    @ManyToOne
    private CharityOrganization charityOrganization;

    @OneToOne(mappedBy = "challenger", cascade = CascadeType.ALL)
    private Challenge challengeAsChallenger;

    @OneToMany(mappedBy = "challenged", cascade = CascadeType.ALL)
    private List<Challenge> challengesAsChallenged;

    @ManyToOne
    private Company company;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL)
    private List<User> members;

    public Team() {
        this.members = new ArrayList<>();
        this.challengesAsChallenged = new ArrayList<>();
    }

    public Team(String name, Company company, CharityOrganization charityOrg, double donationGoal) {
        this.teamName = name;
        this.company = company;
        this.charityOrganization = charityOrg;
        this.donationGoal = donationGoal;
        this.members = new ArrayList<>();
        this.challengesAsChallenged = new ArrayList<>();
    }

    public List<User> getMembers() {
        return this.members;
    }

    public void setMembers(List<User> members) {
        this.members = members;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public double getDonationGoal() {
        return donationGoal;
    }

    public void setDonationGoal(double donationGoal) {
        this.donationGoal = donationGoal;
    }

    public double getFundraiserBox() {
        return fundraiserBox;
    }

    public void setFundraiserBox(double fundraiserBox) {
        this.fundraiserBox = fundraiserBox;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public CharityOrganization getCharityOrganization() {
        return charityOrganization;
    }

    public void setCharityOrganization(CharityOrganization charityOrganization) {
        this.charityOrganization = charityOrganization;
    }

    public Challenge getChallengeAsChallenger() {
        return challengeAsChallenger;
    }

    public void setChallengeAsChallenger(Challenge challengeAsChallenger) {
        this.challengeAsChallenger = challengeAsChallenger;
    }

    public void setChallengesAsChallenged(List<Challenge> challengeAsChallenged) {
        this.challengesAsChallenged = challengeAsChallenged;
    }

    public List<Challenge> getChallengesAsChallenged() {
        return challengesAsChallenged;
    }

    public void updateFundraiserBox(double fundraiserBox) {
        this.fundraiserBox += fundraiserBox;
    }

}
