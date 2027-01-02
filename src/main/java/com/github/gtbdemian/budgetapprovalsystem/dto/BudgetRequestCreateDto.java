package com.github.gtbdemian.budgetapprovalsystem.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BudgetRequestCreateDto {
    private Long budgetAmount;
    private String comment;
    private String title;
}
