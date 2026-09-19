package com.github.gtbdemian.budgetapprovalsystem.controller;

import com.github.gtbdemian.budgetapprovalsystem.domain.Approval;
import com.github.gtbdemian.budgetapprovalsystem.domain.User;
import com.github.gtbdemian.budgetapprovalsystem.service.ApprovalService;
import com.github.gtbdemian.budgetapprovalsystem.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final UserService userService;

    public ApprovalController(ApprovalService approvalService, UserService userService) {
        this.approvalService = approvalService;
        this.userService = userService;
    }

    @PostMapping
    public String insert(Approval approval, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmployeeNumber(userDetails.getUsername());
        approval.setUserId(user.getId());
        approvalService.insert(approval);
        return "redirect:/budget-requests/" + approval.getBudgetRequestId();
    }
}
