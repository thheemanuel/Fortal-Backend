package com.pvt.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class TeamDTO {
    
    private Integer id;
    private String name;
    private double donationGoal;
    private double fundraiserBox;
    private CharityOrganizationDTO charityOrganization;
    private ChallengeDTO challenge;
    private CompanyDTO company;
    private List<UserDTO> members;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public ChallengeDTO getChallenge() {
        return challenge;
    }

    public void setChallenge(ChallengeDTO challenge) {
        this.challenge = challenge;
    }

    public CompanyDTO getCompany() {
        return company;
    }

    public void setCompany(CompanyDTO company) {
        this.company = company;
    }

    public List<UserDTO> getMembers() {
        return members;
    }

    public void setMembers(List<UserDTO> members) {
        this.members = members;
    }

    public CharityOrganizationDTO getCharityOrganization() {
        return charityOrganization;
    }

    public void setCharityOrganization(CharityOrganizationDTO charityOrganization) {
        this.charityOrganization = charityOrganization;
    }

}
