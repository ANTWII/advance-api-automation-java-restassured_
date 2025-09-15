package utilities;
public enum LoanReason {
    PERSONAL("Personal", "loan_reason_personal_text"),
    BUSINESS("Business", "loan_reason_business_text"),
    FEES("Fees", "loan_reason_fees_text"),
    MEDICAL("Medical", "loan_reason_medical_text"),
    PURCHASE_GOODS("Purchase goods", "loan_reason_purchase_goods_text"),
    EMERGENCY("Emergency", "loan_reason_emergency_text"),
    INVENTORY_STOCK_PURCHASE("Inventory / Stock purchase", "loan_reason_inventory_stock_purchase_text"),
    EQUIPMENT_AND_MACHINERY("Equipment / machinery", "loan_reason_equipment_machinery_text"),
    CASH_FLOW_OR_WORKING_CAPITAL("Cash Flow / working capital", "loan_reason_cash_flow_working_capital_text"),
    REFINANCING_A_LOAN("Refinancing a loan", "loan_reason_refinancing_a_loan_text"),
    BUSINESS_EXPANSION("Business expansion", "loan_reason_business_expansion_text"),
    DEBT_CONSOLIDATION("Debt consolidation", "loan_reason_debt_consolidation_text"),
    OTHER("Other", "loan_reason_other_text");

    private final String displayText;
    private final String textKey;

    // Manual constructor
    LoanReason(String displayText, String textKey) {
        this.displayText = displayText;
        this.textKey = textKey;
    }

    // Getter methods
    public String getDisplayText() {
        return displayText;
    }

    public String getTextKey() {
        return textKey;
    }
}