package com.github.gtbdemian.budgetapprovalsystem.service;

import com.github.gtbdemian.budgetapprovalsystem.domain.*;
import com.github.gtbdemian.budgetapprovalsystem.dto.ApprovalDto;
import com.github.gtbdemian.budgetapprovalsystem.mapper.ApprovalMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApprovalService {

    private final ApprovalMapper approvalMapper;
    private final BudgetRequestService budgetRequestService;

    public ApprovalService(ApprovalMapper approvalMapper, BudgetRequestService budgetRequestService) {
        this.approvalMapper = approvalMapper;
        this.budgetRequestService = budgetRequestService;
    }

    public List<ApprovalDto> findByBudgetRequestId(Long budgetRequestId) {
        return approvalMapper.findByBudgetRequestId(budgetRequestId);
    }

    @Transactional
    public void insert(Approval approval) {
        BudgetRequest budgetRequest = budgetRequestService.findById(approval.getBudgetRequestId());
        if (budgetRequest.getStatus() != BudgetRequestStatus.PENDING) {
            throw new IllegalStateException("이미 처리가 끝난 지출품의서 입니다.");
        }

        List<ApprovalDto> approvals = findByBudgetRequestId(approval.getBudgetRequestId());
        boolean firstApproved = false;
        for (ApprovalDto existing : approvals) {
            if (existing.getApprovalStep().equals(approval.getApprovalStep())) {
                throw new IllegalStateException("이미 처리한 결재 단계입니다.");
            }
            if ("1차결재".equals(existing.getApprovalStep()) && existing.getApprovalStatus() == ApprovalStatus.APPROVED) {
                firstApproved = true;
            }
        }

        if ("2차결재".equals(approval.getApprovalStep()) && !firstApproved) {
            throw new IllegalStateException("1차결재 승인 후에 2차결재를 할 수 있습니다.");
        }

        approvalMapper.insert(approval);

        if (approval.getApprovalStatus() == ApprovalStatus.REJECTED) {
            budgetRequest.setStatus(BudgetRequestStatus.REJECTED);
            budgetRequestService.update(budgetRequest);
        } else if ("2차결재".equals(approval.getApprovalStep())) {
            budgetRequest.setStatus(BudgetRequestStatus.APPROVED);
            budgetRequestService.update(budgetRequest);
        }
    }

    public boolean canApprove(BudgetRequest budgetRequest, List<ApprovalDto> approvals, UserRole role) {
        if (role != UserRole.FINANCE && role != UserRole.MANAGER) {
            return false;
        }
        if (budgetRequest.getStatus() != BudgetRequestStatus.PENDING) {
            return false;
        }
        String myStep = (role == UserRole.MANAGER) ? "1차결재" : "2차결재";
        boolean firstApproved = false;
        for (ApprovalDto existing : approvals) {
            if (existing.getApprovalStep().equals(myStep)) {
                return false;
            }
            if ("1차결재".equals(existing.getApprovalStep()) && existing.getApprovalStatus() == ApprovalStatus.APPROVED) {
                firstApproved = true;
            }
        }

        if (role == UserRole.FINANCE && !firstApproved) {
            return false;
        }

        return true;
    }
}
