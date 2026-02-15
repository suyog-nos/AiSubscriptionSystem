/**
 * The AIModel abstract class enforces a strict blueprint for all subscription
 * types.
 * 
 * DESIGN IMPROVEMENTS:
 * 1. ABSTRACT CLASS: Cannot be instantiated directly.
 * 2. IMMUTABILITY: Core fields (name, params, context) are final.
 * 3. DEFENSIVE CONSTRUCTOR: Validates input before object creation.
 */
public abstract class AIModel {
    // Immutable Attributes (Thread-Safe)
    private final String modelName;
    private final int parameterCount;
    private final String contextWindow;

    // Mutable Attribute
    protected double price; // Price might change

    public AIModel(String modelName, double price, int parameterCount, String contextWindow) {
        // Defensive Validation
        if (modelName == null || modelName.trim().isEmpty())
            throw new IllegalArgumentException("Model Name cannot be empty.");
        if (modelName.length() < 2)
            throw new IllegalArgumentException("Model Name must be at least 2 characters.");
        if (price < 0)
            throw new IllegalArgumentException("Price cannot be negative.");
        if (parameterCount < 1)
            throw new IllegalArgumentException("Parameter count must be positive.");
        if (contextWindow == null || !contextWindow.matches("^\\d+(K|k)$"))
            throw new IllegalArgumentException("Context Window must match format like '8K' or '32K'.");

        this.modelName = modelName;
        this.price = price;
        this.parameterCount = parameterCount;
        this.contextWindow = contextWindow;
    }

    // Standard Accessors
    public String getModelName() {
        return modelName;
    }

    public double getPrice() {
        return price;
    }

    public int getParameterCount() {
        return parameterCount;
    }

    public String getContextWindow() {
        return contextWindow;
    }

    // Setters (Only for mutable fields)
    public void setPrice(double price) {
        if (price < 0)
            throw new IllegalArgumentException("Price cannot be negative.");
        this.price = price;
    }

    /**
     * Abstract method enforcing subclasses to provide details.
     */
    public String display() {
        return "Model: " + modelName + " | Price: " + price + " | Params: " + parameterCount + "B | Context: "
                + contextWindow;
    }
}
