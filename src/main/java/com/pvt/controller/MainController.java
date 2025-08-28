package com.pvt.controller;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(path = "/app")
@CrossOrigin
public class MainController {

    @GetMapping("/donate/{teamName}")
    public String getTeamDonationPage() {
        return "donation_page"; // This corresponds to the HTML template name
    }

    @GetMapping("/donate/{teamName}/donation_completed")
    public String getThankYouPage() {
        return "thank_you_page"; // This corresponds to the HTML template name
    }

    @GetMapping("/donate/error")
    public String getErrorPage() {
        return "donation_error_page"; // This corresponds to the HTML template name
    }

}