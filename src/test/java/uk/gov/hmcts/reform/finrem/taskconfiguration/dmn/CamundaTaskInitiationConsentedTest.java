package uk.gov.hmcts.reform.finrem.taskconfiguration.dmn;

import org.camunda.bpm.dmn.engine.DmnDecisionTableResult;
import org.camunda.bpm.dmn.engine.impl.DmnDecisionTableImpl;
import org.camunda.bpm.engine.variable.VariableMap;
import org.camunda.bpm.engine.variable.impl.VariableMapImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import uk.gov.hmcts.reform.finrem.taskconfiguration.DmnDecisionTable;
import uk.gov.hmcts.reform.finrem.taskconfiguration.DmnDecisionTableBaseUnitTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CamundaTaskInitiationConsentedTest extends DmnDecisionTableBaseUnitTest {

    @BeforeAll
    static void initialization() {
        currentDmnDecisionTable = DmnDecisionTable.WA_TASK_INITIATION_DIVORCE_FINANCIALREMEDYMVP2;
    }

    @Test
    void givenUnknownEventShouldReturnEmptyResult() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "unknownEvent");
        inputVariables.putValue("postEventState", "");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void ifThisTestFailsNeedsUpdatingWithYourChanges() {
        DmnDecisionTableImpl logic = (DmnDecisionTableImpl) decision.getDecisionLogic();
        assertThat(logic.getRules())
            .as("Number of defined task initiation rules has changed.")
            .hasSize(8);
    }

    @Test
    void givenAttachScannedDocsWithUnhandledEvidenceShouldCreateProcessScannedDocumentsTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "attachScannedDocs");
        inputVariables.putValue("postEventState", "");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();
        assertThat(result.get("taskId")).isEqualTo("processScannedDocuments");
        assertThat(result.get("name")).isEqualTo("Process Scanned Documents");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);

        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenAttachScannedDocsWithEvidenceHandledNoShouldCreateProcessScannedDocumentsTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "attachScannedDocs");
        inputVariables.putValue("postEventState", "");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("evidenceHandled", false)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();

        assertThat(result.get("taskId")).isEqualTo("processScannedDocuments");
        assertThat(result.get("name")).isEqualTo("Process Scanned Documents");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);

        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenAttachScannedDocsWithEvidenceHandledYesShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "attachScannedDocs");
        inputVariables.putValue("postEventState", "");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("evidenceHandled", true)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenNonAttachScannedDocsEventWithEvidenceHandledNoShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "someOtherEvent");
        inputVariables.putValue("postEventState", "");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("evidenceHandled", false)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenNonAttachScannedDocsEventWithEvidenceHandledAbsentShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "someOtherEvent");
        inputVariables.putValue("postEventState", "");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"FR_approveApplication", "FR_uploadApprovedOrder"})
    void givenTriggerEventWithPensionDocumentsShouldCreateProcessApprovedOrderTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "consentOrderApproved");
        inputVariables.putValue("additionalData", additionalDataWithPensionDocuments(1));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();

        assertThat(result.get("taskId")).isEqualTo("processApprovedOrder");
        assertThat(result.get("name")).isEqualTo("Process Approved Order");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);
        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"FR_approveApplication", "FR_uploadApprovedOrder"})
    void givenTriggerEventWithNoPensionDocumentsShouldNotCreateTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "consentOrderApproved");
        inputVariables.putValue("additionalData", additionalDataWithPensionDocuments(0));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"FR_approveApplication", "FR_uploadApprovedOrder"})
    void givenTriggerEventWithAdditionalDataButNoPensionCollectionShouldNotCreateTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "consentOrderApproved");
        // additionalData.Data is present but has no pensionCollection key, so the gate falls
        // through its null-guard to 0 documents and no task is created
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("someOtherField", "value")));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"FR_approveApplication", "FR_uploadApprovedOrder"})
    void givenTriggerEventWithNoAdditionalDataShouldNotCreateTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "consentOrderApproved");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"FR_approveApplication", "FR_uploadApprovedOrder"})
    void givenTriggerEventWithUnexpectedPostStateShouldNotCreateTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "consentOrderMade");
        inputVariables.putValue("additionalData", additionalDataWithPensionDocuments(1));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenCaseSubmissionWithHelpWithFeesYesShouldCreateCheckHelpWithFeesTask() {
        // BA confirmed the Case Submission event (FR_applicationPaymentSubmission ->
        // applicationSubmitted) triggers the task, gated by helpWithFeesQuestion = "Yes"
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_applicationPaymentSubmission");
        inputVariables.putValue("postEventState", "awaitingHWFDecision");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("helpWithFeesQuestion", true)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();

        assertThat(result.get("taskId")).isEqualTo("checkHelpWithFees");
        assertThat(result.get("name")).isEqualTo("Check Help With Fees");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);
        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenCaseSubmissionWithHelpWithFeesNoShouldNotCreateTask() {
        // A non-HWF submission reaches the same post state, so the helpWithFeesQuestion gate is
        // what distinguishes it - "No" must not create the task
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_applicationPaymentSubmission");
        inputVariables.putValue("postEventState", "awaitingHWFDecision");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("helpWithFeesQuestion", false)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenCaseSubmissionWithHelpWithFeesAbsentShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_applicationPaymentSubmission");
        inputVariables.putValue("postEventState", "awaitingHWFDecision");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenCaseSubmissionWithHelpWithFeesYesButUnexpectedPostStateShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_applicationPaymentSubmission");
        inputVariables.putValue("postEventState", "caseAdded");
        inputVariables.putValue("additionalData", Map.of("Data", Map.of("helpWithFeesQuestion", true)));

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    private static Stream<String> reviewApplicationTriggerEvents() {
        return Stream.of(
            "FR_issueApplication",
            "FR_referToJudgeFromRespondToOrder",
            "FR_HWFAcceptedAndIssue",
            "FR_feeAccountDebitedAndIssue"
        );
    }

    @ParameterizedTest
    @MethodSource("reviewApplicationTriggerEvents")
    void givenTriggerEventIdsAndReferredToJudgeState_whenEvaluated_thenInitiatesReviewApplicationTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "referredToJudge");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);

        assertThat(dmnDecisionTableResult.getResultList())
            .satisfies(result -> assertThat(result.getFirst().get("delayUntil")).isNotNull())
            .usingRecursiveComparison()
            .ignoringFields("delayUntil")
            .isEqualTo(List.of(
                Map.of(
                    "taskId", "reviewApplication",
                    "name", "Review Application",
                    "delayDuration", 0
                )
            ));
    }

    @ParameterizedTest
    @MethodSource("reviewApplicationTriggerEvents")
    void givenTriggerEventIdsAndOtherState_whenEvaluated_thenDoesNotInitiateReviewApplicationTask(String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "someState");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);

        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    private Map<String, Object> populateOrderRefusalCollectionAdditionalData(List<OrderRefusal> orderRefusalList) {
        List<Map<String, Object>> orderRefusalCollection = new ArrayList<>(orderRefusalList.size());
        for (OrderRefusal orderRefusal : orderRefusalList) {

            Map<String, Object> value = new HashMap<>();
            value.put("orderRefusal", orderRefusal.orderRefusal);
            value.put("orderRefusalV2", orderRefusal.orderRefusalV2);
            value.put("orderRefusalOther", orderRefusal.orderRefusalOther);

            String id = Integer.toString(orderRefusalList.indexOf(orderRefusal));
            orderRefusalCollection.add(Map.of("id", id, "value", value));
        }

        return Map.of("orderRefusalCollection", orderRefusalCollection);
    }

    record OrderRefusal(List<String> orderRefusal, List<String> orderRefusalV2, String orderRefusalOther) {}

    @Test
    void givenOrderRefusalV2WithHearingReasonShouldCreateReviewRefusedOrderTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("Hearing fixed for first available date"),
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();
        assertThat(result.get("taskId")).isEqualTo("reviewRefusedOrder");
        assertThat(result.get("name")).isEqualTo("Review Refused Order");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);

        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenOrderRefusalWithHearingReasonShouldCreateReviewRefusedOrderTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusal = new OrderRefusal(
            List.of("Hearing fixed for first available date"),
            null,
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);

        assertThat(dmnDecisionTableResult.getResultList())
            .satisfies(result -> assertThat(result.getFirst().get("delayUntil")).isNotNull())
            .usingRecursiveComparison()
            .ignoringFields("delayUntil")
            .isEqualTo(List.of(
                Map.of(
                    "taskId", "reviewRefusedOrder",
                    "name", "Review Refused Order",
                    "delayDuration", 0
                )
            ));
    }

    @Test
    void givenOrderRefusalV2WithManualFreeTextReasonShouldCreateReviewRefusedOrderTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");
        // a non-hearing standard reason, but a manual free-text reason has been entered

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            "Please clarify the pension figures"
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().get("taskId")).isEqualTo("reviewRefusedOrder");
    }

    @Test
    void givenOrderRefusalV2WithOnlyOtherReasonsAndNoFreeTextShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenOrderRefusalV2WithOnlyWhiteSpaceInOrderRefusalOtherShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            "         "
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenOrderRefusalV2WithExtraWhiteSpaceInOrderRefusalOtherShouldCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            "     word    "
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);

        assertThat(dmnDecisionTableResult.getResultList())
            .satisfies(result -> assertThat(result.getFirst().get("delayUntil")).isNotNull())
            .usingRecursiveComparison()
            .ignoringFields("delayUntil")
            .isEqualTo(List.of(
                Map.of(
                    "taskId", "reviewRefusedOrder",
                    "name", "Review Refused Order",
                    "delayDuration", 0
                )
            ));
    }

    @Test
    void givenOrderRefusalWithNoRefusalCollectionShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenOrderRefusalV2WithHearingReasonButUnexpectedPostStateShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "readyForHearing");

        OrderRefusal orderRefusal = new OrderRefusal(
            null,
            List.of("Hearing fixed for first available date"),
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(List.of(orderRefusal)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenOrderRefusalV2WithTaskCreatedFromPreviousRecordButNotValidForMostRecentShouldNotCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusalValidForTask = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            "Please clarify the pension figures"
        );
        OrderRefusal orderRefusalNotValidForTask = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(
                List.of(orderRefusalValidForTask, orderRefusalNotValidForTask)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult.getResultList()).isEmpty();
    }

    @Test
    void givenOrderRefusalV2WithNoTaskCreatedFromPreviousRecordButValidForMostRecentShouldCreateTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_orderRefusal");
        inputVariables.putValue("postEventState", "orderMade");

        OrderRefusal orderRefusalValidForTask = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            "Please clarify the pension figures"
        );
        OrderRefusal orderRefusalNotValidForTask = new OrderRefusal(
            null,
            List.of("The D81 incomplete"),
            ""
        );

        inputVariables.putValue("additionalData", Map.of(
            "Data", populateOrderRefusalCollectionAdditionalData(
                List.of(orderRefusalNotValidForTask, orderRefusalValidForTask)))
        );

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        assertThat(dmnDecisionTableResult).hasSize(1);
        assertThat(dmnDecisionTableResult.getFirst().get("taskId")).isEqualTo("reviewRefusedOrder");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "FR_applicationPaymentSubmission",
        "FR_caseSubmissionFromAwaitingInfo",
        "FR_caseSubmissionFromInfoReceived",
        "FR_paymentMadeFromHWF",
        "FR_paymenetMade",
        "FR_paymentMadeFromAwaitingPayment",
        "FR_HWFDecisionMade",
        "FR_HWFDecisionMadeFromAwaitingPayment" })
    void givenCheckAndIssueApplicationTriggerEventIds_whenEvaluated_thenInitiatesCheckAndIssueApplicationTask(
        String eventId) {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", eventId);
        inputVariables.putValue("postEventState", "applicationSubmitted");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);

        assertThat(dmnDecisionTableResult.getResultList())
            .satisfies(result -> assertThat(result.getFirst().get("delayUntil")).isNotNull())
            .usingRecursiveComparison()
            .ignoringFields("delayUntil")
            .isEqualTo(List.of(
                Map.of(
                    "taskId", "checkAndIssueApplication",
                    "name", "Check and Issue Application",
                    "delayDuration", 0
                )
            ));
    }

    private static Map<String, Object> additionalDataWithPensionDocuments(int numberOfDocuments) {
        List<Map<String, Object>> pensionCollection = IntStream.range(0, numberOfDocuments)
            .mapToObj(i -> Map.<String, Object>of("id", String.valueOf(i)))
            .toList();
        return Map.of("Data", Map.of("pensionCollection", pensionCollection));
    }

    @Test
    void givenRespondToOrderEventReceivedWithValidPostEventStateCreatesReviewOrderResponseTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_respondToOrder");
        inputVariables.putValue("postEventState", "responseReceived");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();
        assertThat(result).containsEntry("taskId", "reviewOrderResponse");
        assertThat(result.get("name")).isEqualTo("Review Order Response");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);

        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenRespondToOrderEventRecievedWithInValidPostEventStateDoesNotCreatesReviewOrderResponseTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_respondToOrder");
        inputVariables.putValue("postEventState", "");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).isEmpty();
    }

    @Test
    void givenSubmitResponseEventReceivedWithValidPostEventStateCreatesCheckResponseReceivedTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "FR_solUploadDocumentv2");
        inputVariables.putValue("postEventState", "infoReceived");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).hasSize(1);
        Map<String, Object> result = results.getFirst();
        assertThat(result).containsEntry("taskId", "checkResponseReceived");
        assertThat(result.get("name")).isEqualTo("Check Response Received");
        assertThat(result.get("delayDuration")).isEqualTo(0);
        assertThat(result.get("processCategories")).isEqualTo(null);

        // delayUntil is a json map; its delayUntil value is now() so it is non-deterministic
        @SuppressWarnings("unchecked")
        Map<String, Object> delayUntil = (Map<String, Object>) result.get("delayUntil");
        assertThat(delayUntil.get("delayUntilIntervalDays")).isEqualTo("0");
        assertThat(delayUntil.get("delayUntil")).isNotNull();
    }

    @Test
    void givenSubmitResponseEventReceivedWithInValidPostEventStateDoesNotCreateCheckResponseReceivedTask() {
        VariableMap inputVariables = new VariableMapImpl();
        inputVariables.putValue("eventId", "checkResponseReceived");
        inputVariables.putValue("postEventState", "");

        DmnDecisionTableResult dmnDecisionTableResult = evaluateDmnTable(inputVariables);
        List<Map<String, Object>> results = dmnDecisionTableResult.getResultList();

        assertThat(results).isEmpty();
    }
}
