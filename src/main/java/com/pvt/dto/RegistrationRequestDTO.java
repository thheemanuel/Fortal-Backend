package com.pvt.dto;

public class RegistrationRequestDTO {
    
    private String username;
    private String password;
    private String name;
    private String voucherCode;
    private String teamName;
    private String charityName;
    private String donationGoal;
    private boolean createNewTeam;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = voucherCode;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getCharityName() {
        return charityName;
    }

    public void setCharityName(String charityName) {
        this.charityName = charityName;
    }

    public String getDonationGoal() {
        return donationGoal;
    }

    public void setDonationGoal(String donationGoal) {
        this.donationGoal = donationGoal;
    }

    public boolean isCreateNewTeam() {
        return createNewTeam;
    }

    public void setCreateNewTeam(boolean createNewTeam) {
        this.createNewTeam = createNewTeam;
    }

}
