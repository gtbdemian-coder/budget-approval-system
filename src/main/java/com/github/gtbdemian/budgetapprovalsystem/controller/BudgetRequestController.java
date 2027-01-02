package com.github.gtbdemian.budgetapprovalsystem.controller;

import com.github.gtbdemian.budgetapprovalsystem.domain.BudgetRequest;
import com.github.gtbdemian.budgetapprovalsystem.domain.BudgetRequestStatus;
import com.github.gtbdemian.budgetapprovalsystem.domain.User;
import com.github.gtbdemian.budgetapprovalsystem.dto.ApprovalDto;
import com.github.gtbdemian.budgetapprovalsystem.dto.BudgetRequestCreateDto;
import com.github.gtbdemian.budgetapprovalsystem.service.ApprovalService;
import com.github.gtbdemian.budgetapprovalsystem.service.BudgetRequestService;
import com.github.gtbdemian.budgetapprovalsystem.service.CustomUserDetails;
import com.github.gtbdemian.budgetapprovalsystem.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/budget-requests")
public class BudgetRequestController {

    private final BudgetRequestService budgetRequestService;
    private final ApprovalService approvalService;
    private final UserService userService;

    public BudgetRequestController(BudgetRequestService budgetRequestService, ApprovalService approvalService, UserService userService) {
        this.budgetRequestService = budgetRequestService;
        this.approvalService = approvalService;
        this.userService = userService;
    }

    /** 예산신청서 전체 목록 조회 */
    @GetMapping
    public String findAll(Model model) {
        List<BudgetRequest> budgetRequests = budgetRequestService.findAll();
        model.addAttribute("budgetRequests", budgetRequests);
        return "budget-request/list";
    }

    /** 예산신청서 단건 조회 */
    @GetMapping("/{id}")
    public String findById(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        BudgetRequest budgetRequest = budgetRequestService.findById(id);
        List<ApprovalDto> approvals = approvalService.findByBudgetRequestId(id);

        User user = userDetails.getUser();
        boolean canApprove = approvalService.canApprove(budgetRequest, approvals, user.getRole());
        boolean canEdit = budgetRequestService.canEdit(budgetRequest, approvals, user.getId());

        model.addAttribute("budgetRequest", budgetRequest);
        model.addAttribute("approvals", approvals);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canEdit", canEdit);
        return "budget-request/detail";
    }

    /** 예산신청서 신규 등록 */
    @PostMapping
    public String insert(BudgetRequestCreateDto dto, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();

        BudgetRequest budgetRequest = new BudgetRequest();
        budgetRequest.setTitle(dto.getTitle());
        budgetRequest.setBudgetAmount(dto.getBudgetAmount());
        budgetRequest.setComment(dto.getComment());
        budgetRequest.setUserId(user.getId());
        budgetRequest.setStatus(BudgetRequestStatus.PENDING);

        budgetRequestService.insert(budgetRequest);
        return "redirect:/budget-requests";
    }

    /** 예산신청서 수정조회 */
    @GetMapping("/{id}/update")
    public String updateForm(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        BudgetRequest budgetRequest = budgetRequestService.findById(id);
        List<ApprovalDto> approvals = approvalService.findByBudgetRequestId(id);

        if (!budgetRequestService.canEdit(budgetRequest, approvals, userDetails.getUser().getId())) {
            throw new IllegalStateException("수정할 수 없는 신청서입니다.");
        }

        model.addAttribute("budgetRequest", budgetRequest);
        return "budget-request/update";
    }


    /** 예산신청서 수정입력 */
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id, BudgetRequestCreateDto dto, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();

        BudgetRequest budgetRequest = budgetRequestService.findById(id);
        List<ApprovalDto> approvals = approvalService.findByBudgetRequestId(id);

        if (!budgetRequestService.canEdit(budgetRequest, approvals, user.getId())) {
            throw new IllegalStateException("수정할 수 없는 신청서입니다.");
        }

        budgetRequest.setTitle(dto.getTitle());
        budgetRequest.setBudgetAmount(dto.getBudgetAmount());
        budgetRequest.setComment(dto.getComment());

        budgetRequestService.update(budgetRequest);
        return "redirect:/budget-requests";
    }

    /** 예산신청서 삭제 */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        budgetRequestService.delete(id);
        return "redirect:/budget-requests";
    }

    /** 예산신청서 작성 폼 페이지 이동 */
    @GetMapping("/new")
    public String form() {
        return "budget-request/form";
    }
}
