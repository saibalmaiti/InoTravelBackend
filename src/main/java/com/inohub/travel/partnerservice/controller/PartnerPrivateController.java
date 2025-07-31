package com.inohub.travel.partnerservice.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/partner")
@Hidden
public class PartnerPrivateController {
    @GetMapping("/test")
    public String test() {
        return "Partner token protection working";
    }
}
