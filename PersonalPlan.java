/**
 * PersonalPlan represents individualized AI access.
 * 
 * DESIGN IMPROVEMENTS:
 * 1. DEFENSIVE CONSTRUCTOR: Ensures quota is positive.
 * 2. OVERRIDE VALIDATION: Overrides display with strict format.
 * 3. BUSINESS LOGIC: Enforces quota rules before usage.
 */
public class PersonalPlan extends AIModel {
    private int remainingPrompts;

    public PersonalPlan(String modelName, double price, int parameterCount, String contextWindow,
            int remainingPrompts) {
        super(modelName, price, parameterCount, contextWindow);
        if (remainingPrompts < 1)
            throw new IllegalArgumentException("Initial Quota must be at least 1.");

        this.remainingPrompts = remainingPrompts;
    }

    public int getRemainingPrompts() {
        return remainingPrompts;
    }

    public String purchaseAdditionalPrompts(int amount) {
        if (amount < 1)
            throw new IllegalArgumentException("Purchase amount must be positive.");
        this.remainingPrompts += amount;
        return "Purchased " + amount + " prompts. New Total: " + this.remainingPrompts;
    }

    public String makePrompt(String promptText, int responseLength) {
        if (promptText == null || promptText.trim().isEmpty())
            throw new IllegalArgumentException("Prompt cannot be empty.");

        if (this.remainingPrompts <= 0)
            return "Error: Quota depleted. Purchase more prompts.";

        // Hypothetical Logic: if response > context window context window, fail
        this.remainingPrompts--;
        return "Prompt processed (" + promptText.length() + " chars). Length: " + responseLength + " | Remaining: "
                + this.remainingPrompts;
    }

    @Override
    public String display() {
        return super.display() + " | Remaining Prompts: " + remainingPrompts;
    }
}
