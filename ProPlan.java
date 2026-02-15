import java.util.ArrayList;

/**
 * ProPlan represents enterprise team access.
 * 
 * DESIGN IMPROVEMENTS:
 * 1. REAL TEAM LOGIC: Stores actual NAMES using ArrayList<String>.
 * 2. UNIQUE CONSTRAINTS: Prevents duplicate members.
 * 3. CAPACITY CHECKS: Prevents slot overflow.
 * 4. DEFENSIVE METHODS: Validates names before adding.
 */
public class ProPlan extends AIModel {
    private int maxSlots;
    private ArrayList<String> teamMembers;

    public ProPlan(String modelName, double price, int parameterCount, String contextWindow, int maxSlots) {
        super(modelName, price, parameterCount, contextWindow);
        if (maxSlots < 1)
            throw new IllegalArgumentException("Max Slots must be at least 1.");

        this.maxSlots = maxSlots;
        this.teamMembers = new ArrayList<>();
    }

    public int getAvailableSlots() {
        return maxSlots - teamMembers.size();
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public String addTeamMember(String name) {
        if (name == null || name.trim().isEmpty())
            return "Error: Name cannot be empty.";

        if (teamMembers.contains(name))
            return "Error: Member '" + name + "' already exists.";

        if (teamMembers.size() >= maxSlots)
            return "Error: Max slots (" + maxSlots + ") reached. Upgrade plan.";

        teamMembers.add(name);
        return "Member '" + name + "' added. Slots left: " + getAvailableSlots();
    }

    public String removeTeamMember(String name) {
        if (!teamMembers.contains(name))
            return "Error: Member '" + name + "' not found.";

        teamMembers.remove(name);
        return "Member '" + name + "' removed. Slots left: " + getAvailableSlots();
    }

    @Override
    public String display() {
        return super.display() + " | Slots: " + getAvailableSlots() + "/" + maxSlots + " | Members: "
                + teamMembers.toString();
    }
}
