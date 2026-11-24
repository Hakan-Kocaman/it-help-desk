package com.hakan.webproject.application.activity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/activity")
public class ActivityController {
    private final ActivityService _activityService;
    @GetMapping
    public String GetActivity(@AuthenticationPrincipal UUID accountId, Model model){
        var result = _activityService.GetActivity(accountId);
        model.addAttribute("activity", result);
        return "activity";
    }
}
