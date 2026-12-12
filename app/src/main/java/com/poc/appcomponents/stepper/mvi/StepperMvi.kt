package com.poc.appcomponents.stepper.mvi

/**
 * Visual state of a single step in a stepper workflow.
 * [LOADING] represents an asynchronous step (payment authorization, KYC check,
 * live service status polling, etc.) while the workflow is locked.
 */
enum class StepStatus {
    COMPLETED,
    ACTIVE,
    LOADING,
    UPCOMING,
    ERROR
}

/**
 * Runtime state of one step inside the active workflow.
 *
 * @param processingActionLabel When non-null, pressing Continue runs this step
 * asynchronously and shows a loading indicator until it resolves.
 */
data class StepperItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val status: StepStatus = StepStatus.UPCOMING,
    val summary: String = "",
    val processingActionLabel: String? = null
)

/**
 * Sector that a stepper workflow belongs to. Every catalog example uses a
 * different sector so the demos do not repeat the same business domain.
 */
enum class StepperSector(val label: String, val badgeColorHex: Long) {
    RETAIL_PAYMENTS("Retail Payments", 0xFF3F51B5),
    UTILITY_SERVICES("Utility Services", 0xFF00897B),
    TELECOM_BILLING("Telecom Billing", 0xFFF57C00),
    CONSUMER_BANKING("Consumer Banking", 0xFF8E24AA),
    HEALTHCARE("Healthcare", 0xFFC62828)
}

/**
 * Immutable template for one step of an example workflow.
 *
 * @param processingAction Non-null turns the step into an async/loading step and
 * supplies the label of the primary button that starts it.
 */
data class StepperStepTemplate(
    val title: String,
    val subtitle: String,
    val processingAction: String? = null
)

/**
 * Catalog entry describing a complete sector-specific stepper workflow.
 */
data class StepperExampleItem(
    val id: Int,
    val title: String,
    val sector: StepperSector,
    val summary: String,
    val details: String,
    val keyFeatures: List<String>,
    val steps: List<StepperStepTemplate>,
    val processingMessage: String,
    val supportsStatusRefresh: Boolean = false
)

/**
 * Five production-style stepper workflows, each from a different sector.
 * Async/loading steps are marked through [StepperStepTemplate.processingAction].
 */
val STEPPER_EXAMPLES = listOf(
    StepperExampleItem(
        id = 1,
        title = "Secure Card Payment Authorization",
        sector = StepperSector.RETAIL_PAYMENTS,
        summary = "Card checkout → 3-D Secure → gateway authorization → receipt.",
        details = "Retail payment stepper covering order review, billing capture, bank 3-D Secure " +
            "verification, an asynchronous gateway authorization with live loading feedback, and " +
            "receipt generation.",
        keyFeatures = listOf(
            "Order & amount review",
            "3-D Secure challenge",
            "Async payment authorization",
            "Receipt generation"
        ),
        processingMessage = "Contacting payment gateway and authorizing card…",
        steps = listOf(
            StepperStepTemplate(
                title = "Order Summary",
                subtitle = "Review cart items, taxes, and the payable amount"
            ),
            StepperStepTemplate(
                title = "Billing & Shipping",
                subtitle = "Confirm delivery address and invoice details"
            ),
            StepperStepTemplate(
                title = "Card & 3-D Secure",
                subtitle = "Enter card details and complete bank verification"
            ),
            StepperStepTemplate(
                title = "Payment Authorization",
                subtitle = "Encrypt and authorize the transaction with the issuer bank",
                processingAction = "Authorize Payment"
            ),
            StepperStepTemplate(
                title = "Receipt & Confirmation",
                subtitle = "Download the receipt and track order fulfillment"
            )
        )
    ),
    StepperExampleItem(
        id = 2,
        title = "Smart Meter Service Activation",
        sector = StepperSector.UTILITY_SERVICES,
        summary = "Track a new electricity connection from request to live meter.",
        details = "Service-status stepper for a utility provider. Each stage performs an asynchronous " +
            "status poll with loading feedback, and the live status refresh action re-checks the " +
            "current stage without advancing.",
        keyFeatures = listOf(
            "Live status polling",
            "Field survey tracking",
            "Meter provisioning",
            "Refreshable service state"
        ),
        processingMessage = "Polling the utility provider for live status…",
        supportsStatusRefresh = true,
        steps = listOf(
            StepperStepTemplate(
                title = "Service Request",
                subtitle = "Connection request logged and validated by the utility",
                processingAction = "Submit Service Request"
            ),
            StepperStepTemplate(
                title = "Field Survey",
                subtitle = "Engineer inspects the meter room and load requirements",
                processingAction = "Schedule Survey"
            ),
            StepperStepTemplate(
                title = "Meter Installation",
                subtitle = "Install the smart meter and provision the network SIM",
                processingAction = "Provision Meter"
            ),
            StepperStepTemplate(
                title = "Network Activation",
                subtitle = "Energize the grid connection and verify telemetry",
                processingAction = "Activate Service"
            ),
            StepperStepTemplate(
                title = "Service Live",
                subtitle = "Connection active; the billing cycle has started",
                processingAction = "Confirm Service Live"
            )
        )
    ),
    StepperExampleItem(
        id = 3,
        title = "Telecom & Broadband Bill Payment",
        sector = StepperSector.TELECOM_BILLING,
        summary = "Fetch a telecom bill, choose a method, settle dues, get a receipt.",
        details = "Bill-payments stepper with an asynchronous outstanding-bill fetch, wallet/UPI/card " +
            "selection, asynchronous payment posting, and an instant downloadable receipt.",
        keyFeatures = listOf(
            "Async bill fetch",
            "Saved payment methods",
            "Payment posting",
            "Instant receipt"
        ),
        processingMessage = "Posting payment to the telecom biller…",
        steps = listOf(
            StepperStepTemplate(
                title = "Biller & Account",
                subtitle = "Select the telecom operator and enter the account number"
            ),
            StepperStepTemplate(
                title = "Outstanding Bill",
                subtitle = "Retrieve the latest unbilled, current, and overdue amounts",
                processingAction = "Fetch Bill"
            ),
            StepperStepTemplate(
                title = "Payment Method",
                subtitle = "Choose wallet, UPI, net banking, or a saved card"
            ),
            StepperStepTemplate(
                title = "Payment Processing",
                subtitle = "Debit the selected account and post payment to the biller",
                processingAction = "Pay Bill"
            ),
            StepperStepTemplate(
                title = "Payment Receipt",
                subtitle = "Payment posted; view or share the digital receipt"
            )
        )
    ),
    StepperExampleItem(
        id = 4,
        title = "Personal Loan Application",
        sector = StepperSector.CONSUMER_BANKING,
        summary = "Offer → KYC → credit assessment → e-sign → disbursement.",
        details = "Consumer-lending stepper with asynchronous KYC verification, bureau and affordability " +
            "assessment, digital sanction-letter signing, and asynchronous fund disbursement — each " +
            "long-running check exposes a loading state.",
        keyFeatures = listOf(
            "EMI plan selection",
            "Async KYC verification",
            "Credit bureau check",
            "Digital e-sign & disbursal"
        ),
        processingMessage = "Running verification with banking partners…",
        steps = listOf(
            StepperStepTemplate(
                title = "Loan Offer",
                subtitle = "Choose amount, tenure, and a monthly EMI plan"
            ),
            StepperStepTemplate(
                title = "Identity & KYC",
                subtitle = "Verify PAN, Aadhaar, and address proof",
                processingAction = "Verify KYC"
            ),
            StepperStepTemplate(
                title = "Credit Assessment",
                subtitle = "Run the bureau check and affordability scoring",
                processingAction = "Run Credit Check"
            ),
            StepperStepTemplate(
                title = "Agreement & e-Sign",
                subtitle = "Review the sanction letter and sign digitally"
            ),
            StepperStepTemplate(
                title = "Disbursement",
                subtitle = "Transfer funds to the registered bank account",
                processingAction = "Disburse Funds"
            )
        )
    ),
    StepperExampleItem(
        id = 5,
        title = "Hospital Admission & Insurance Pre-Auth",
        sector = StepperSector.HEALTHCARE,
        summary = "Admission booking → records → insurer pre-auth → deposit → bed.",
        details = "Healthcare admission stepper with insurance pre-authorization and deposit confirmation " +
            "executed as asynchronous steps with loading feedback before the bed is allocated.",
        keyFeatures = listOf(
            "Ward & consultant selection",
            "Insurance pre-authorization",
            "Refundable deposit",
            "Bed allocation"
        ),
        processingMessage = "Verifying coverage with the insurance provider…",
        steps = listOf(
            StepperStepTemplate(
                title = "Consultant & Ward",
                subtitle = "Choose the consultant, ward class, and admission slot"
            ),
            StepperStepTemplate(
                title = "Patient Records",
                subtitle = "Upload ID, insurance policy, and medical history"
            ),
            StepperStepTemplate(
                title = "Insurance Pre-Authorization",
                subtitle = "Insurer validates coverage and approves the estimate",
                processingAction = "Verify Insurance"
            ),
            StepperStepTemplate(
                title = "Deposit & Bed Allocation",
                subtitle = "Pay the refundable deposit and confirm bed allocation",
                processingAction = "Confirm Admission"
            ),
            StepperStepTemplate(
                title = "Admission Confirmed",
                subtitle = "Bed assigned; discharge desk briefing scheduled"
            )
        )
    )
)

/**
 * Immutable UI state for the stepper catalog + active workflow.
 */
data class StepperUiState(
    val examples: List<StepperExampleItem> = STEPPER_EXAMPLES,
    val selectedExampleId: Int? = null,
    val currentStepIndex: Int = 0,
    val steps: List<StepperItem> = emptyList(),
    val isCompleted: Boolean = false,
    val isProcessing: Boolean = false,
    val processingStepIndex: Int? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val selectedExample: StepperExampleItem?
        get() = examples.firstOrNull { it.id == selectedExampleId }
}

/**
 * MVI Actions for the stepper catalog and workflow screens.
 */
sealed interface StepperUiAction {
    data class OnSelectExample(val exampleId: Int?) : StepperUiAction
    data object OnNextStep : StepperUiAction
    data object OnPreviousStep : StepperUiAction
    data class OnStepClicked(val index: Int) : StepperUiAction
    data object OnResetStepper : StepperUiAction
    data class OnUpdateStepSummary(val index: Int, val summary: String) : StepperUiAction
    data object OnRefreshStatus : StepperUiAction
}

/**
 * One-time side effects for the stepper screens.
 */
sealed interface StepperUiEffect {
    data class ShowToast(val message: String) : StepperUiEffect
    data object OnStepperFinished : StepperUiEffect
}
