//package com.example.ims.controller;
//
//import com.example.ims.dto.AnalyticsDashboardDTO;
//import com.example.ims.service.AnalyticsService;
//import org.springframework.web.bind.annotation.CrossOrigin;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/analytics")
//@CrossOrigin(origins = "http://localhost:3000")
//public class AnalyticsController {
//
//    private final AnalyticsService service;
//
//    public AnalyticsController(AnalyticsService service) {
//        this.service = service;
//    }
//
//    @GetMapping("/dashboard")
//    public AnalyticsDashboardDTO dashboard() {
//        return service.getDashboard();
//    }
//}
