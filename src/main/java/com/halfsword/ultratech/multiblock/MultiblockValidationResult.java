package com.halfsword.ultratech.multiblock;

import java.util.List;

public record MultiblockValidationResult(List<MultiblockValidationIssue> issues) {
    public boolean isFormed() {
        return issues.isEmpty();
    }

    public MultiblockValidationIssue firstIssue() {
        return issues.isEmpty() ? null : issues.get(0);
    }
}
