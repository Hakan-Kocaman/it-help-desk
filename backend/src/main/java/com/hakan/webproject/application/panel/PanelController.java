package com.hakan.webproject.application.panel;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/panel")
@RequiredArgsConstructor
public class PanelController {

    //private final ReportService reportService;

//    @GetMapping("/reports")
//    public String reports(Model model) {
//        model.addAttribute("statusCounts", reportService.getStatusCounts());
//        model.addAttribute("totalTickets", reportService.getTotalTickets());
//        model.addAttribute("averageRating", reportService.getAverageRating());
//        return "reports";
//    }
}