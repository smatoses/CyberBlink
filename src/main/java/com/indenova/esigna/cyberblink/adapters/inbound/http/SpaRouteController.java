package com.indenova.esigna.cyberblink.adapters.inbound.http;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class SpaRouteController {

    @GetMapping("/access/{locator}")
    public String accessRoute(@PathVariable String locator) {
        return "forward:/index.html";
    }

    @GetMapping("/status/{statusToken}")
    public String statusRoute(@PathVariable String statusToken) {
        return "forward:/index.html";
    }
}