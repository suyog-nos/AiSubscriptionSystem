import java.util.ArrayList;

/**
 * This class extends AIModel to represent an enterprise team plan.
 * It manages a list of team members and enforces slot limits.
 * 
 * The design demonstrates the use of collections (ArrayList) to
 * manage dynamic data structures within a fixed-capacity model.
 * 
 * It ensures that team size constraints are respected and prevents
 * duplicate member entries.
 */
public class ProPlan extends AIModel {

    /*
     * Instance variables manage the team structure.
     * The ArrayList stores names of active team members.
     * The maxSlots integer defines the hard limit on team size.
     */
    private int maxSlots;
    private ArrayList<String> teamMembers;

    /**
     * Constructs a ProPlan object with defined slot capacity.
     * It initializes the team storage structure and validates
     * that the maximum slots are within the allowed range.
     * 
     * @param modelName      Name of the AI model
     * @param price          Price per one lakh tokens
     * @param parameterCount Number of parameters in billions
     * @param contextWindow  Context window size
     * @param maxSlots       Maximum number of team members allowed
     */
    public ProPlan(String modelName, double price, int parameterCount, String contextWindow, int maxSlots) {
        super(modelName, price, parameterCount, contextWindow);

        // =====================================================
        // SECTION: Capacity Validation
        // =====================================================
        if (maxSlots < 1 || maxSlots > 100)
            throw new IllegalArgumentException("Max Slots must be between 1 and 100.");

        this.maxSlots = maxSlots;
        this.teamMembers = new ArrayList<>();
    }

    /**
     * Calculates the number of remaining empty slots.
     * 
     * @return The difference between maximum capacity and current team size
     */
    public int getAvailableSlots() {
        return maxSlots - teamMembers.size();
    }

    /**
     * Retrieves the maximum team capacity.
     * 
     * @return The total number of slots
     */
    public int getMaxSlots() {
        return maxSlots;
    }

    /**
     * Attempts to add a new member to the team list.
     * 
     * The method performs multiple checks:
     * 1. Validates the name format (not empty).
     * 2. Checks if the member already exists (prevent duplicates).
     * 3. Checks if there is available capacity.
     * 
     * @param name The name of the team member to add
     * @return Success or error message
     */
    public String addTeamMember(String name) {
        if (name == null || name.trim().length() < 2 || name.trim().length() > 40)
            return "Error: Name must be 2-40 characters.";

        if (!name.matches("[a-zA-Z ]+"))
            return "Error: Name must contain letters only.";

        if (teamMembers.contains(name))
            return "Error: Member '" + name + "' already exists.";

        if (teamMembers.size() >= maxSlots)
            return "Error: Max slots (" + maxSlots + ") reached. Upgrade plan.";

        teamMembers.add(name);
        return "Member '" + name + "' added. Slots left: " + getAvailableSlots();
    }

    /**
     * Removes an existing member from the team list.
     * 
     * The method verifies that the member exists in the list
     * before attempting removal.
     * 
     * @param name The name of the member to remove
     * @return Success or error message
     */
    public String removeTeamMember(String name) {
        if (!teamMembers.contains(name))
            return "Error: Member '" + name + "' not found.";

        teamMembers.remove(name);
        return "Member '" + name + "' removed. Slots left: " + getAvailableSlots();
    }

    /**
     * Displays full details of the pro plan.
     * This includes the base model details plus the current team status.
     * 
     * @return Formatted string containing model info and team summary
     */
    @Override
    public String display() {
        return super.display() + " | Slots: " + getAvailableSlots() + "/" + maxSlots + " | Members: "
                + teamMembers.toString();
    }
}
