/**
 * This class extends AIModel and represents a personal subscription plan.
 * It introduces additional behaviour related to monthly prompt quotas.
 * 
 * The class demonstrates inheritance and method overriding to extend
 * functionality while preserving the structure defined in the parent class.
 * 
 * It manages the remaining prompt count and processes usage requests.
 */
public class PersonalPlan extends AIModel {

    /*
     * Instance variable to track the number of prompts available to the user.
     * This field is private to ensure that modifications only occur through
     * controlled methods like purchaseAdditionalPrompts or makePrompt.
     */
    private int remainingPrompts;

    /**
     * Constructs a PersonalPlan object with the provided attributes.
     * The constructor validates that the initial quota is within the allowed range.
     * 
     * @param modelName        Name of the AI model
     * @param price            Price per one lakh tokens
     * @param parameterCount   Number of parameters in billions
     * @param contextWindow    Context window size
     * @param remainingPrompts Initial number of prompts allocated
     */
    public PersonalPlan(String modelName, double price, int parameterCount, String contextWindow,
            int remainingPrompts) {
        super(modelName, price, parameterCount, contextWindow);

        // =====================================================
        // SECTION: Validation Logic
        // =====================================================
        if (remainingPrompts < 1 || remainingPrompts > 10000)
            throw new IllegalArgumentException("Initial Quota must be between 1 and 10000.");

        this.remainingPrompts = remainingPrompts;
    }

    /**
     * Retrieves the current number of remaining prompts.
     * 
     * @return The remaining prompt count
     */
    public int getRemainingPrompts() {
        return remainingPrompts;
    }

    /**
     * Attempts to add additional prompts to the personal plan quota.
     * 
     * The method first validates that the provided amount is positive
     * and within reasonable limits (1-5000). If the value is valid,
     * it updates the remaining prompt count.
     * 
     * @param amount Number of prompts to purchase
     * @return Message indicating success or failure
     */
    public String purchaseAdditionalPrompts(int amount) {
        if (amount < 1 || amount > 5000)
            return "Error: Purchase amount must be between 1 and 5000.";

        this.remainingPrompts += amount;
        return "Purchased " + amount + " prompts. New Total: " + this.remainingPrompts;
    }

    /**
     * Simulates the processing of a prompt request.
     * 
     * The method checks if sufficient prompts are available. If quota allows,
     * it decrements the count and returns a success message.
     * If the quota is depleted, it returns an error message.
     * 
     * @param promptText     The text of the prompt to process
     * @param responseLength Expected length of the response
     * @return Result message of the operation
     */
    public String makePrompt(String promptText, int responseLength) {
        // =====================================================
        // SECTION: Input Validation
        // =====================================================
        if (promptText == null || promptText.trim().isEmpty())
            return "Error: Prompt cannot be empty.";

        // Check character limit on prompt text if needed, though prompt said input
        // field limited

        if (responseLength < 1 || responseLength > 8192)
            return "Error: Response length must be between 1 and 8192.";

        if (this.remainingPrompts <= 0)
            return "Error: Quota depleted. Purchase more prompts.";

        this.remainingPrompts--;
        return "Prompt processed (" + promptText.length() + " chars). Length: " + responseLength + " | Remaining: "
                + this.remainingPrompts;
    }

    /**
     * Displays full details of the personal plan.
     * This method calls the parent class display method
     * and extends the returned information with prompt quota details.
     * 
     * @return Formatted string containing all plan attributes
     */
    @Override
    public String display() {
        return super.display() + " | Remaining Prompts: " + remainingPrompts;
    }
}
