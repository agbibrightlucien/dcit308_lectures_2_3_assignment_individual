import java.util.PriorityQueue;

public class GhanaServiceCentre {
    private CircularQueue normalQueue;
    private CorrectionDeque correctionDeque;
    private PriorityQueue<Request> urgentQueue;
    private ActionStack actions;

    private int overflowCount = 0;
    private int servedCount = 0;
    private int urgentServed = 0;
    private int normalServed = 0;
    private int correctionServed = 0;
    private int totalEstimatedMinutesServed = 0;
    private int urgencyBonus;

    public GhanaServiceCentre(int normalCapacity, int correctionCapacity, int urgencyBonus) {
        this.normalQueue = new CircularQueue(normalCapacity);
        this.correctionDeque = new CorrectionDeque(correctionCapacity);
        this.urgencyBonus = urgencyBonus;
        this.actions = new ActionStack(200);

        this.urgentQueue = new PriorityQueue<>((a, b) -> {
            // Higher priority score should be served first.
            return Integer.compare(computePriority(b), computePriority(a));
        });
    }

    public int computePriority(Request request) {
        // TODO 19: Design a priority score.
        // Required minimum: urgencyLevel must matter most.
        // Suggested formula:
        // (urgencyLevel * 10) + urgencyBonus - estimatedMinutes + small arrival fairness adjustment
        int priority = (request.urgencyLevel * 10) + urgencyBonus - request.estimatedMinutes + request.arrivalOrder;
        return priority;
    }

    public void admitRequest(Request request) {
        // TODO 20: Route request into the correct structure.
        // Rule 1: If needsCorrection is true, add to correctionDeque.
        // Rule 2: Else if urgencyLevel >= 4, add to urgentQueue.
        // Rule 3: Else add to normalQueue.
        // Rule 4: If any bounded structure is full, increase overflowCount.
        // Rule 5: Push an ActionRecord for successful admissions.
        if (request.needsCorrection) {
            if (correctionDeque.addRear(request)) {
                actions.push(new ActionRecord("ADMIT_CORRECTION", request));
            } else {
                overflowCount++;
            }
        } else if (request.urgencyLevel >= 4) {
            if (urgentQueue.offer(request)) {
                actions.push(new ActionRecord("ADMIT_URGENT", request));
            } else {
                overflowCount++;
            }
        } else {
            if (normalQueue.enqueue(request)) {
                actions.push(new ActionRecord("ADMIT_NORMAL", request));
            } else {
                overflowCount++;
            }
        }
    }

    public Request serveNextRequest() {
        // TODO 21: Serve urgentQueue first, then correctionDeque, then normalQueue.
        // TODO 22: Update served counters and totalEstimatedMinutesServed.
        // TODO 23: Push a SERVE action onto the stack.
        Request request = null;
        if (!urgentQueue.isEmpty()) {
            request = urgentQueue.poll();
            servedCount++;
            urgentServed++;
            totalEstimatedMinutesServed += request.estimatedMinutes;
            actions.push(new ActionRecord("SERVE", request));
        } else if (!correctionDeque.isEmpty()) {
            request = correctionDeque.removeFront();
            servedCount++;
            correctionServed++;
            totalEstimatedMinutesServed += request.estimatedMinutes;
            actions.push(new ActionRecord("SERVE", request));
        } else if (!normalQueue.isEmpty()) {
            request = normalQueue.dequeue();
            servedCount++;
            normalServed++;
            totalEstimatedMinutesServed += request.estimatedMinutes;
            actions.push(new ActionRecord("SERVE", request));
        }
        return request;
    }

    public void undoLastAction() {
        // TODO 24: Pop the last action and reverse it where possible.
        // Minimum acceptable behaviour:
        // - If the last action was SERVE, re-admit the request using admitRequest(request).
        // - If the last action was an admission, explain in your report how you handled or limited undo.
        // Stronger solution: remove the exact request from the structure it entered.
        ActionRecord action = actions.pop();
        if (action != null) {
            if ("SERVE".equals(action.actionType)) {
                // Reverse statistics
                servedCount--;
                totalEstimatedMinutesServed -= action.request.estimatedMinutes;
                
                if (action.request.needsCorrection) {
                    correctionServed--;
                } else if (action.request.urgencyLevel >= 4) {
                    urgentServed--;
                } else {
                    normalServed--;
                }
                
                // Re-admit the request
                admitRequest(action.request);
            }
        }
    }

    public void printReport() {
        System.out.println("--- FINAL REPORT ---");
        System.out.println("Served total: " + servedCount);
        System.out.println("Urgent served: " + urgentServed);
        System.out.println("Correction served: " + correctionServed);
        System.out.println("Normal served: " + normalServed);
        System.out.println("Overflow count: " + overflowCount);
        System.out.println("Remaining urgent: " + urgentQueue.size());
        System.out.println("Remaining correction: " + correctionDeque.size());
        System.out.println("Remaining normal: " + normalQueue.size());
        double avg = servedCount == 0 ? 0.0 : (double) totalEstimatedMinutesServed / servedCount;
        System.out.printf("Average estimated minutes served: %.2f%n", avg);
    }
}
