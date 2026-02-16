/**
 * This class represents the base structure of an AI subscription model.
 * It stores common attributes shared by all subscription plans and
 * provides general behaviour that can be inherited by subclasses.
 * 
 * The design follows object oriented principles such as encapsulation
 * and inheritance. Specific behaviours are implemented in child classes
 * to maintain separation of responsibilities.
 * 
 * This class does not handle GUI operations or file handling logic.
 */
public abstract class AIModel {

    /*
     * Instance variables represent the core properties of the AI model.
     * These fields are kept private or final to enforce encapsulation
     * and prevent direct modification from outside the class.
     */
    private final String modelName;
    private final int parameterCount;
    private final String contextWindow;
    protected double price;

    /**
     * Constructs an AIModel object with the provided attributes.
     * The constructor ensures that the object is fully initialised
     * at the time of creation and enforces strict data validation rules.
     * 
     * @param modelName      Name of the AI model
     * @param price          Price per one lakh tokens
     * @param parameterCount Number of parameters in billions
     * @param contextWindow  Context window size (e.g., "8K", "32K")
     */
    public AIModel(String modelName, double price, int parameterCount, String contextWindow) {
        // =====================================================
        // SECTION: Defensive Validation
        // =====================================================

        if (modelName == null || modelName.trim().length() < 2 || modelName.trim().length() > 50)
            throw new IllegalArgumentException("Model Name must be between 2 and 50 characters.");

        // Basic alphanumeric regex check
        if (!modelName.matches("[a-zA-Z0-9 ]+"))
            throw new IllegalArgumentException("Model Name must contain alphanumeric characters only.");

        if (price < 0.1 || price > 100000.0)
            throw new IllegalArgumentException("Price must be between 0.1 and 100000.0.");

        if (parameterCount < 1 || parameterCount > 10000)
            throw new IllegalArgumentException("Parameter count must be between 1 and 10000.");

        // Context window validation - simplified check to match common inputs or
        // dropdowns
        if (contextWindow == null)
            throw new IllegalArgumentException("Context Window cannot be null.");

        this.modelName = modelName;
        this.price = price;
        this.parameterCount = parameterCount;
        this.contextWindow = contextWindow;
    }

    /**
     * Retrieves the name of the AI model.
     * 
     * @return The model name string
     */
    public String getModelName() {
        return modelName;
    }

    /**
     * Retrieves the price per one lakh tokens.
     * 
     * @return The price as a double
     */
    public double getPrice() {
        return price;
    }

    /**
     * Retrieves the parameter count in billions.
     * 
     * @return The parameter count as an integer
     */
    public int getParameterCount() {
        return parameterCount;
    }

    /**
     * Retrieves the context window size.
     * 
     * @return The context window string (e.g., "8K")
     */
    public String getContextWindow() {
        return contextWindow;
    }

    /**
     * Updates the price of the AI model.
     * 
     * The method validates that the new price falls within the
     * acceptable range before applying changes to ensure data integrity.
     * 
     * @param price The new price to set
     */
    public void setPrice(double price) {
        if (price < 0.1 || price > 100000.0)
            throw new IllegalArgumentException("Price must be between 0.1 and 100000.0.");
        this.price = price;
    }

    /**
     * Returns a formatted string representation of the AI model.
     * This method is intended to be overridden by subclasses to include
     * specific plan details.
     * 
     * @return Formatted string containing common model attributes
     */
    public String display() {
        return "Model: " + modelName + " | Price: " + price + " | Params: " + parameterCount + "B | Context: "
                + contextWindow;
    }
}
