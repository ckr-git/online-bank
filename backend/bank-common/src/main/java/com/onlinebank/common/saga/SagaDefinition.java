package com.onlinebank.common.saga;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SagaDefinition {
    private String sagaType;
    private List<StepDefinition> steps;

    public StepDefinition getStep(Integer stepOrder) {
        return steps.stream()
                .filter(step -> step.getStepOrder().equals(stepOrder))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Step not found: " + stepOrder));
    }

    public static SagaDefinition fromType(String sagaType) {
        return switch (sagaType) {
            case "CROSS_SERVICE_TRANSFER" -> new SagaDefinition(sagaType, List.of(
                    new StepDefinition(1, "DEBIT_SOURCE_ACCOUNT", "bank-account", "saga.transfer.debit", "saga.transfer.debit.compensate"),
                    new StepDefinition(2, "CREDIT_TARGET_ACCOUNT", "bank-account", "saga.transfer.credit", "saga.transfer.credit.compensate"),
                    new StepDefinition(3, "CREATE_LEDGER_ENTRY", "bank-ledger", "saga.transfer.ledger", "saga.transfer.ledger.compensate")
            ));
            case "LOAN_DISBURSEMENT" -> new SagaDefinition(sagaType, List.of(
                    new StepDefinition(1, "CREATE_LOAN_RECORD", "bank-account", "saga.loan.create", "saga.loan.create.compensate"),
                    new StepDefinition(2, "CREDIT_CUSTOMER_ACCOUNT", "bank-account", "saga.loan.credit", "saga.loan.credit.compensate"),
                    new StepDefinition(3, "CREATE_LEDGER_ENTRY", "bank-ledger", "saga.loan.ledger", "saga.loan.ledger.compensate")
            ));
            case "LOAN_REPAYMENT" -> new SagaDefinition(sagaType, List.of(
                    new StepDefinition(1, "DEBIT_CUSTOMER_ACCOUNT", "bank-account", "saga.repayment.debit", "saga.repayment.debit.compensate"),
                    new StepDefinition(2, "UPDATE_LOAN_STATUS", "bank-account", "saga.repayment.update", "saga.repayment.update.compensate"),
                    new StepDefinition(3, "CREATE_LEDGER_ENTRY", "bank-ledger", "saga.repayment.ledger", "saga.repayment.ledger.compensate")
            ));
            default -> throw new IllegalArgumentException("Unknown saga type: " + sagaType);
        };
    }

    @Data
    @AllArgsConstructor
    public static class StepDefinition {
        private Integer stepOrder;
        private String stepName;
        private String serviceName;
        private String actionTopic;
        private String compensateTopic;
    }
}
