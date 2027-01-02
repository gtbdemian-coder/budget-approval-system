package com.github.gtbdemian.budgetapprovalsystem.service;

import com.github.gtbdemian.budgetapprovalsystem.domain.BudgetRequest;
import com.github.gtbdemian.budgetapprovalsystem.domain.BudgetRequestStatus;
import com.github.gtbdemian.budgetapprovalsystem.dto.ApprovalDto;
import com.github.gtbdemian.budgetapprovalsystem.mapper.BudgetRequestMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BudgetRequestService {

    private final BudgetRequestMapper budgetRequestMapper;

    public BudgetRequestService(BudgetRequestMapper budgetRequestMapper) {
        this.budgetRequestMapper = budgetRequestMapper;
    }

    public List<BudgetRequest> findAll() {
        return budgetRequestMapper.findAll();
    }

    public BudgetRequest findById(Long id) {
        return budgetRequestMapper.findById(id);
    }

    public int countByUserIdAndStatus(Long userId, BudgetRequestStatus status) {
        return budgetRequestMapper.countByUserIdAndStatus(userId, status);
    }

    public void insert(BudgetRequest budgetRequest) {
        budgetRequestMapper.insert(budgetRequest);
    }

    public void update(BudgetRequest budgetRequest) {
        budgetRequestMapper.update(budgetRequest);
    }

    public void delete(Long id) {
        budgetRequestMapper.delete(id);
    }

    public boolean canEdit(BudgetRequest budgetRequest, List<ApprovalDto> approvals, Long userId) {
        if (!budgetRequest.getUserId().equals(userId)) {
            return false;
        }

        if (budgetRequest.getStatus() != BudgetRequestStatus.PENDING) {
            return false;
        }

        if (!approvals.isEmpty()) {
            return false;
        }

        return true;
    }
}
