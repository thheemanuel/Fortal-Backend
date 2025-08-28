package com.pvt.controller;

import java.io.InputStream;
import java.security.KeyStore;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.pvt.dto.PaymentRequestDTO;
import com.pvt.entity.Team;
import com.pvt.repository.TeamRepository;

@RestController
@RequestMapping("/app/swish")
@ResponseBody
public class SwishController {

    @Autowired
    private TeamRepository teamRepository;

    @Value("classpath:certificates/myCertificate.p12")
    private Resource certificateResource;

    @PostMapping("/createPaymentRequest")
    public ResponseEntity<?> createPaymentRequest(@RequestBody String requestPayload) {
        try {
            // Load certificate from classpath resource
            InputStream certificateInputStream = certificateResource.getInputStream();
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(certificateInputStream, "swish".toCharArray());

            // Set up RestTemplate with SSL client authentication
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.setRequestFactory(new SslClientHttpRequestFactory(keyStore, "swish"));

            // Set up headers
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = "https://staging.getswish.pub.tds.tieto.com/swish-cpcapi/api/v1/paymentrequests";
            HttpEntity<String> entity = new HttpEntity<>(requestPayload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            // Check if the response contains a Location header
            HttpHeaders responseHeaders = response.getHeaders();
            if (responseHeaders.containsKey(HttpHeaders.LOCATION)) {
                String paymentRequestUrl = responseHeaders.getFirst(HttpHeaders.LOCATION);
                return ResponseEntity.status(HttpStatus.CREATED)
                        .header(HttpHeaders.LOCATION, paymentRequestUrl)
                        .body("Payment request created successfully. Location: " + paymentRequestUrl);
            } else {
                return ResponseEntity.status(HttpStatus.CREATED).body("Payment request created successfully.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create payment request. Error: " + e.getMessage());
        }
    }

    @GetMapping("/getPaymentRequest/{id}")
    public ResponseEntity<?> getPaymentRequest(@PathVariable String id) {
        try {
            // Load certificate from classpath resource
            InputStream certificateInputStream = certificateResource.getInputStream();
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(certificateInputStream, "swish".toCharArray());

            // Set up RestTemplate with SSL client authentication
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.setRequestFactory(new SslClientHttpRequestFactory(keyStore, "swish"));

            // Set up headers
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Make GET request to external API
            String url = "https://staging.getswish.pub.tds.tieto.com/cpc-swish/api/v1/paymentrequests/" + id;
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers),
                    String.class);

            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch payment request. Error: " + e.getMessage());
        }
    }

    @PostMapping("/callback")
    public void handleSwishCallback(@RequestBody PaymentRequestDTO swishPaymentRequest) {
        // Extract relevant information from the callback;
        String status = swishPaymentRequest.getStatus();
        String teamName = swishPaymentRequest.getMessage();
        int amount = swishPaymentRequest.getAmount().intValue();
        // Handle payment status accordingly
        if (status.equalsIgnoreCase("PAID")) {
            Team team = teamRepository.findByTeamName(teamName);
            team.updateFundraiserBox(amount);
            teamRepository.save(team);
        } else if (status.equalsIgnoreCase("DECLINED")) {
            // Payment was declined, handle accordingly
        } else if (status.equalsIgnoreCase("ERROR")) {
            // Error occurred, handle accordingly
        } else if (status.equalsIgnoreCase("CANCELLED")) {
            // Payment was cancelled, handle accordingly
        } else {
            // Unknown status, handle accordingly
        }
    }

}
