import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.io.*;

/**
 * The SubscriptionGUI class provides a professional, strictly separated
 * multi-page interface for the AI Subscription System.
 * 
 * Its primary purpose is to allow users to create, manage, and persist
 * different types of AI subscription plans (Personal and Pro).
 * 
 * DESIGN PATTERNS:
 * 1. CardLayout: Used for efficient navigation between functional pages.
 * 2. Event-Driven Programming: ActionListeners handle all user interactions.
 * 3. Validation-First Approach: All inputs are validated before processing.
 * 
 * The class manages the main application window (JFrame) and coordinates
 * interactions between the user interface and the underlying data model.
 */
public class SubscriptionGUI extends JFrame implements ActionListener {

    private ArrayList<AIModel> plans;

    // Layout Management
    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    // --- PERSONAL PAGE COMPONENTS ---
    private JTextField txtP_Name, txtP_Price, txtP_Params, txtP_Quota;
    private JComboBox<String> cmbP_Context;
    private JButton btnAddPersonal;

    // --- PRO PAGE COMPONENTS ---
    private JTextField txtPro_Name, txtPro_Price, txtPro_Params, txtPro_Slots;
    private JComboBox<String> cmbPro_Context;
    private JButton btnAddPro;

    // --- MANAGE PERSONAL COMPONENTS ---
    private JTextField txtM_PersonalIndex;
    private JButton btnM_LoadPersonal;
    private JTextField txtM_PromptText, txtM_ResponseLength, txtM_PurchaseAmount;
    private JButton btnM_GivePrompt, btnM_PurchasePrompts;
    private JTextArea txtM_PersonalLog;

    // --- MANAGE PRO COMPONENTS ---
    private JTextField txtM_ProIndex;
    private JButton btnM_LoadPro;
    private JTextField txtM_TeamMemberName;
    private JButton btnM_AddMember, btnM_RemoveMember;
    private JLabel lblM_ProStats_Available, lblM_ProStats_Total, lblM_ProStats_Status, lblM_ProStats_Count;
    private JTextArea txtM_ProLog;

    // --- SYSTEM COMPONENTS ---
    private JButton btnExport, btnLoad, btnClear;

    // --- DASHBOARD LABELS ---
    private JLabel lblTotalPlans, lblTotalPersonal, lblTotalPro;
    private JLabel lblTotalPrompts, lblTotalSlots;

    // --- OUTPUT LOG ---
    private JTextArea systemLog;

    public SubscriptionGUI() {
        plans = new ArrayList<>();

        setTitle("AI Subscription System - Professional Framework");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 900); // Increased size
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // 1. Navigation Panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        navPanel.setBackground(new Color(245, 245, 245));
        navPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        navPanel.add(createNavButton("Dashboard"));
        navPanel.add(createNavButton("Personal Plan"));
        navPanel.add(createNavButton("Pro Plan"));
        navPanel.add(createNavButton("Manage Personal"));
        navPanel.add(createNavButton("Manage Pro"));
        navPanel.add(createNavButton("File & System"));

        add(navPanel, BorderLayout.NORTH);

        // 2. Main Content
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        mainContentPanel.add(createDashboardPage(), "Dashboard");
        mainContentPanel.add(createPersonalPage(), "Personal Plan");
        mainContentPanel.add(createProPage(), "Pro Plan");
        mainContentPanel.add(createManagePersonalPage(), "Manage Personal");
        mainContentPanel.add(createManageProPage(), "Manage Pro");
        mainContentPanel.add(createSystemPage(), "File & System");

        add(mainContentPanel, BorderLayout.CENTER);

        // 3. System Log
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(new EmptyBorder(10, 40, 20, 40));
        logPanel.setPreferredSize(new Dimension(1100, 140));

        systemLog = new JTextArea();
        systemLog.setEditable(false);
        systemLog.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollLog = new JScrollPane(systemLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "System Event Log",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 14)));

        logPanel.add(scrollLog, BorderLayout.CENTER);
        add(logPanel, BorderLayout.SOUTH);

        setVisible(true);
        updateDashboardStats();
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(160, 40));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> {
            cardLayout.show(mainContentPanel, text);
            if (text.equals("Dashboard"))
                updateDashboardStats();
        });
        return btn;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(200, 35));
        btn.setFocusPainted(false);
        btn.addActionListener(this);
        return btn;
    }

    private void addLabeledFieldWithHint(JPanel p, String labelText, JComponent inputComponent, String hintText,
            int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Label
        gbc.gridx = 0;
        gbc.gridy = y * 2;
        gbc.weightx = 0.4; // Label takes 40% width
        gbc.insets = new Insets(8, 20, 4, 10);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
        p.add(lbl, gbc);

        // Component
        inputComponent.setPreferredSize(new Dimension(300, 32));
        gbc.gridx = 1;
        gbc.weightx = 0.6; // Field takes 60%
        gbc.insets = new Insets(8, 0, 0, 20);
        p.add(inputComponent, gbc);

        // Hint
        JLabel hint = new JLabel(hintText);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(Color.GRAY);
        gbc.gridx = 1;
        gbc.gridy = y * 2 + 1;
        gbc.insets = new Insets(0, 0, 12, 20);
        p.add(hint, gbc);
    }

    // =====================================================
    // SECTION: Page Creation Methods
    // =====================================================

    private JPanel createDashboardPage() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 40, 40));
        panel.setBorder(new EmptyBorder(40, 60, 40, 60));

        JPanel statsPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "System Overview",
                TitledBorder.CENTER, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 16)));

        lblTotalPlans = new JLabel("Total Plans: 0", SwingConstants.CENTER);
        lblTotalPersonal = new JLabel("Total Personal Plans: 0", SwingConstants.CENTER);
        lblTotalPro = new JLabel("Total Pro Plans: 0", SwingConstants.CENTER);
        lblTotalPrompts = new JLabel("Total Prompts: 0", SwingConstants.CENTER);
        lblTotalSlots = new JLabel("Total Slots: 0", SwingConstants.CENTER);

        Font f = new Font("SansSerif", Font.PLAIN, 16);
        lblTotalPlans.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotalPersonal.setFont(f);
        lblTotalPro.setFont(f);
        lblTotalPrompts.setFont(f);
        lblTotalSlots.setFont(f);

        statsPanel.add(Box.createVerticalStrut(10));
        statsPanel.add(lblTotalPlans);
        statsPanel.add(lblTotalPersonal);
        statsPanel.add(lblTotalPro);
        statsPanel.add(lblTotalPrompts);
        statsPanel.add(lblTotalSlots);

        panel.add(statsPanel);

        JTextArea guide = new JTextArea("\n  System Navigation Guide:\n\n" +
                "  1. Personal Plan: Create individual plans.\n" +
                "  2. Pro Plan: Create team-based plans.\n" +
                "  3. Manage Personal: Operations for valid personal plans.\n" +
                "  4. Manage Pro: Operations for valid pro plans.\n" +
                "  5. File & System: Save/Load data.");
        guide.setFont(new Font("SansSerif", Font.ITALIC, 14));
        guide.setEditable(false);
        guide.setBackground(new Color(245, 245, 245));
        guide.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(guide);

        return panel;
    }

    private JPanel createPersonalPage() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel title = new JLabel("Create New Personal Plan");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrapper.add(title);
        wrapper.add(Box.createVerticalStrut(30));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Plan Configuration", TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(20, 40, 20, 40)));
        formPanel.setMaximumSize(new Dimension(800, 550));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtP_Name = new JTextField();
        txtP_Price = new JTextField();
        txtP_Params = new JTextField();
        cmbP_Context = new JComboBox<>(new String[] { "8K", "16K", "32K", "64K", "128K" });
        txtP_Quota = new JTextField();
        btnAddPersonal = createActionButton("Add Personal Plan");

        addLabeledFieldWithHint(formPanel, "Model Name:", txtP_Name,
                "Allowed: 2 to 50 characters. Letters and numbers only.", 0);
        addLabeledFieldWithHint(formPanel, "Price (1L):", txtP_Price, "Range: 0.1 to 100000.0", 1);
        addLabeledFieldWithHint(formPanel, "Params (B):", txtP_Params, "Range: 1 to 10000 billions", 2);
        addLabeledFieldWithHint(formPanel, "Context:", cmbP_Context, "Select from predefined context windows.", 3);
        addLabeledFieldWithHint(formPanel, "Initial Quota:", txtP_Quota, "Range: 1 to 10000 prompts", 4);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 0, 10, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(btnAddPersonal, gbc);

        wrapper.add(formPanel);
        wrapper.add(Box.createVerticalGlue());

        return wrapper;
    }

    private JPanel createProPage() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel title = new JLabel("Create New Pro Plan");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrapper.add(title);
        wrapper.add(Box.createVerticalStrut(30));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Plan Configuration", TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(20, 40, 20, 40)));
        formPanel.setMaximumSize(new Dimension(800, 550));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtPro_Name = new JTextField();
        txtPro_Price = new JTextField();
        txtPro_Params = new JTextField();
        cmbPro_Context = new JComboBox<>(new String[] { "8K", "16K", "32K", "64K", "128K" });
        txtPro_Slots = new JTextField();
        btnAddPro = createActionButton("Add Pro Plan");

        addLabeledFieldWithHint(formPanel, "Model Name:", txtPro_Name,
                "Allowed: 2 to 50 characters. Letters and numbers only.", 0);
        addLabeledFieldWithHint(formPanel, "Price (1L):", txtPro_Price, "Range: 0.1 to 100000.0", 1);
        addLabeledFieldWithHint(formPanel, "Params (B):", txtPro_Params, "Range: 1 to 10000 billions", 2);
        addLabeledFieldWithHint(formPanel, "Context:", cmbPro_Context, "Select from predefined context windows.", 3);
        addLabeledFieldWithHint(formPanel, "Initial Slots:", txtPro_Slots, "Range: 1 to 100 slots", 4);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 0, 10, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(btnAddPro, gbc);

        wrapper.add(formPanel);
        wrapper.add(Box.createVerticalGlue());

        return wrapper;
    }

    private JPanel createManagePersonalPage() {
        JPanel contentWrapper = new JPanel();
        contentWrapper.setLayout(new BoxLayout(contentWrapper, BoxLayout.Y_AXIS));
        contentWrapper.setBorder(new EmptyBorder(20, 60, 20, 60)); // Extra side margin

        // 1. Selector
        txtM_PersonalIndex = new JTextField();
        btnM_LoadPersonal = createActionButton("Load Plan");
        JPanel selectPanel = createSelectionPanel("Select Target Plan", txtM_PersonalIndex, btnM_LoadPersonal,
                "Enter index shown in Display All.");
        selectPanel.setMaximumSize(new Dimension(900, 100));
        selectPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentWrapper.add(selectPanel);

        contentWrapper.add(Box.createVerticalStrut(25));

        // 2. Operations
        JPanel opsPanel = new JPanel(new GridBagLayout());
        opsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Personal Operations", TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(20, 30, 20, 30)));
        opsPanel.setMaximumSize(new Dimension(900, 420));
        opsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtM_PromptText = new JTextField();
        txtM_ResponseLength = new JTextField();
        btnM_GivePrompt = createActionButton("Give Prompt");
        txtM_PurchaseAmount = new JTextField();
        btnM_PurchasePrompts = createActionButton("Purchase Prompts");

        addLabeledFieldWithHint(opsPanel, "Prompt Text:", txtM_PromptText, "Max 200 characters.", 0);
        addLabeledFieldWithHint(opsPanel, "Response Len:", txtM_ResponseLength, "Range: 1 to 8192 tokens", 1);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 0, 25, 0);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        opsPanel.add(btnM_GivePrompt, gbc);

        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JSeparator sep = new JSeparator();
        sep.setPreferredSize(new Dimension(800, 2));
        gbc.insets = new Insets(0, 50, 20, 50);
        opsPanel.add(sep, gbc);

        addLabeledFieldWithHint(opsPanel, "Purchase Amt:", txtM_PurchaseAmount, "Range: 1 to 5000 prompts", 3);

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 0, 10, 0);
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        opsPanel.add(btnM_PurchasePrompts, gbc);

        contentWrapper.add(opsPanel);
        contentWrapper.add(Box.createVerticalStrut(25));

        // 3. Log
        txtM_PersonalLog = new JTextArea();
        JPanel outputPanel = createOutputPanel("Personal Execution Log", txtM_PersonalLog);
        outputPanel.setMaximumSize(new Dimension(900, 150));
        outputPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentWrapper.add(outputPanel);

        return contentWrapper;
    }

    private JPanel createManageProPage() {
        JPanel contentWrapper = new JPanel();
        contentWrapper.setLayout(new BoxLayout(contentWrapper, BoxLayout.Y_AXIS));
        contentWrapper.setBorder(new EmptyBorder(20, 60, 20, 60));

        // 1. Selector
        txtM_ProIndex = new JTextField();
        btnM_LoadPro = createActionButton("Load Plan");
        JPanel selectPanel = createSelectionPanel("Select Target Plan", txtM_ProIndex, btnM_LoadPro,
                "Enter index shown in Display All.");
        selectPanel.setMaximumSize(new Dimension(900, 100));
        selectPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentWrapper.add(selectPanel);

        contentWrapper.add(Box.createVerticalStrut(25));

        // 2 & 3 Stats and Ops
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setMaximumSize(new Dimension(900, 450));
        centerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 30, 0)); // Wider gaps
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Plan Statistics", TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(15, 15, 15, 15)));
        statsPanel.setMaximumSize(new Dimension(900, 110));
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblM_ProStats_Available = createStatLabel("-");
        lblM_ProStats_Total = createStatLabel("-");
        lblM_ProStats_Count = createStatLabel("-");
        lblM_ProStats_Status = createStatLabel("-");

        statsPanel.add(createStatBox("Available", lblM_ProStats_Available));
        statsPanel.add(createStatBox("Capacity", lblM_ProStats_Total));
        statsPanel.add(createStatBox("Team Size", lblM_ProStats_Count));
        statsPanel.add(createStatBox("Status", lblM_ProStats_Status));

        centerPanel.add(statsPanel);
        centerPanel.add(Box.createVerticalStrut(30));

        // Team Management
        JPanel teamPanel = new JPanel();
        teamPanel.setLayout(new BoxLayout(teamPanel, BoxLayout.Y_AXIS));
        teamPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Team Management", TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(20, 30, 20, 30)));
        teamPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtM_TeamMemberName = new JTextField();
        txtM_TeamMemberName.setMaximumSize(new Dimension(500, 35));

        btnM_AddMember = createActionButton("Add Member");
        btnM_RemoveMember = createActionButton("Remove Member");

        JPanel nameContainer = new JPanel(new GridBagLayout());
        addLabeledFieldWithHint(nameContainer, "Member Name:", txtM_TeamMemberName, "Letters only. 2 to 40 characters.",
                0);

        teamPanel.add(Box.createVerticalStrut(15));
        teamPanel.add(nameContainer);
        teamPanel.add(Box.createVerticalStrut(25));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        btnPanel.add(btnM_AddMember);
        btnPanel.add(btnM_RemoveMember);
        teamPanel.add(btnPanel);
        teamPanel.add(Box.createVerticalStrut(15));

        centerPanel.add(teamPanel);
        contentWrapper.add(centerPanel);

        contentWrapper.add(Box.createVerticalStrut(25));

        // 4. Log
        txtM_ProLog = new JTextArea();
        JPanel outputPanel = createOutputPanel("Pro Execution Log", txtM_ProLog);
        outputPanel.setMaximumSize(new Dimension(900, 150));
        outputPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentWrapper.add(outputPanel);

        return contentWrapper;
    }

    private JPanel createSystemPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        btnExport = createActionButton("Export Data");
        btnLoad = createActionButton("Load Data");
        btnClear = createActionButton("Clear Fields");
        btnClear.setForeground(Color.RED);

        Dimension d = new Dimension(400, 50);
        btnExport.setPreferredSize(d);
        btnLoad.setPreferredSize(d);
        btnClear.setPreferredSize(d);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(btnExport, gbc);

        gbc.gridy = 1;
        panel.add(btnLoad, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(50, 0, 0, 0);
        panel.add(btnClear, gbc);

        return panel;
    }

    private JPanel createSelectionPanel(String title, JTextField txtIndex, JButton btnLoad, String hintText) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, title, TitledBorder.DEFAULT_JUSTIFICATION,
                        TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)),
                new EmptyBorder(10, 20, 10, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 5, 15);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        p.add(new JLabel("Plan Index:"), gbc);

        txtIndex.setPreferredSize(new Dimension(100, 32));
        gbc.gridx = 1;
        p.add(txtIndex, gbc);

        btnLoad.setPreferredSize(new Dimension(180, 35));
        gbc.gridx = 2;
        p.add(btnLoad, gbc);

        JLabel hint = new JLabel(hintText);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(Color.GRAY);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        p.add(hint, gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        p.add(Box.createHorizontalGlue(), gbc);

        return p;
    }

    private JPanel createOutputPanel(String title, JTextArea textArea) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(null, title, TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION, new Font("SansSerif", Font.BOLD, 14)));
        p.setPreferredSize(new Dimension(700, 140));

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        p.add(new JScrollPane(textArea), BorderLayout.CENTER);

        return p;
    }

    private JLabel createStatLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private JPanel createStatBox(String title, JLabel label) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setForeground(Color.GRAY);

        p.add(t, BorderLayout.NORTH);
        p.add(label, BorderLayout.CENTER);
        return p;
    }

    private boolean validateModelName(JTextField field) {
        String input = field.getText().trim();
        if (input.isEmpty() || input.length() < 2 || input.length() > 50 || !input.matches("[a-zA-Z0-9 ]+")) {
            showError("Invalid Model Name. Use 2 to 50 alphanumeric characters.");
            return false;
        }
        return true;
    }

    private boolean validatePrice(JTextField field) {
        try {
            double val = Double.parseDouble(field.getText().trim());
            if (val < 0.1 || val > 100000.0)
                throw new NumberFormatException();
            return true;
        } catch (NumberFormatException e) {
            showError("Price must be between 0.1 and 100000.");
            return false;
        }
    }

    private boolean validateInteger(JTextField field, int min, int max, String fieldName) {
        try {
            int val = Integer.parseInt(field.getText().trim());
            if (val < min || val > max)
                throw new NumberFormatException();
            return true;
        } catch (NumberFormatException e) {
            showError(fieldName + " must be between " + min + " and " + max + ".");
            return false;
        }
    }

    private boolean validateIndex(JTextField field) {
        try {
            int idx = Integer.parseInt(field.getText().trim());
            if (idx < 0 || idx >= plans.size()) {
                showError("Invalid index. Enter a valid index number (0 - " + (plans.isEmpty() ? 0 : plans.size() - 1)
                        + ").");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showError("Index must be a valid number.");
            return false;
        }
    }

    private boolean validateMemberName(JTextField field) {
        String input = field.getText().trim();
        if (input.length() < 2 || input.length() > 40 || !input.matches("[a-zA-Z ]+")) {
            showError("Invalid member name. Use 2 to 40 letters only.");
            return false;
        }
        return true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        try {
            if (src == btnAddPersonal) {
                if (!validateModelName(txtP_Name))
                    return;
                if (!validatePrice(txtP_Price))
                    return;
                if (!validateInteger(txtP_Params, 1, 10000, "Parameter count"))
                    return;
                if (!validateInteger(txtP_Quota, 1, 10000, "Initial quota"))
                    return;

                String context = (String) cmbP_Context.getSelectedItem();

                AIModel m = new PersonalPlan(
                        txtP_Name.getText(),
                        Double.parseDouble(txtP_Price.getText()),
                        Integer.parseInt(txtP_Params.getText()),
                        context,
                        Integer.parseInt(txtP_Quota.getText()));
                plans.add(m);
                logSuccess("Personal Plan Added", plans.size() - 1);
            } else if (src == btnAddPro) {
                if (!validateModelName(txtPro_Name))
                    return;
                if (!validatePrice(txtPro_Price))
                    return;
                if (!validateInteger(txtPro_Params, 1, 10000, "Parameter count"))
                    return;
                if (!validateInteger(txtPro_Slots, 1, 100, "Team slots"))
                    return;

                String context = (String) cmbPro_Context.getSelectedItem();

                AIModel m = new ProPlan(
                        txtPro_Name.getText(),
                        Double.parseDouble(txtPro_Price.getText()),
                        Integer.parseInt(txtPro_Params.getText()),
                        context,
                        Integer.parseInt(txtPro_Slots.getText()));
                plans.add(m);
                logSuccess("Pro Plan Added", plans.size() - 1);
            } else if (src == btnM_LoadPersonal) {
                if (validateIndex(txtM_PersonalIndex)) {
                    int idx = Integer.parseInt(txtM_PersonalIndex.getText());
                    if (plans.get(idx) instanceof PersonalPlan) {
                        txtM_PersonalLog.append("[LOAD] Personal Plan loaded.\n");
                        log("Personal Plan loaded at index " + idx);
                    } else {
                        showError("Index " + idx + " is NOT a Personal Plan.");
                    }
                }
            } else if (src == btnM_GivePrompt) {
                if (validateIndex(txtM_PersonalIndex)) {
                    int idx = Integer.parseInt(txtM_PersonalIndex.getText());
                    if (!(plans.get(idx) instanceof PersonalPlan)) {
                        showError("Load a Personal Plan first.");
                        return;
                    }
                    String prompt = txtM_PromptText.getText();
                    if (prompt.isEmpty() || prompt.length() > 200) {
                        showError("Prompt text must be 1-200 chars.");
                        return;
                    }
                    if (!validateInteger(txtM_ResponseLength, 1, 8192, "Response length"))
                        return;

                    String res = ((PersonalPlan) plans.get(idx)).makePrompt(prompt,
                            Integer.parseInt(txtM_ResponseLength.getText()));
                    txtM_PersonalLog.append(res + "\n");
                    updateDashboardStats();
                }
            } else if (src == btnM_PurchasePrompts) {
                if (validateIndex(txtM_PersonalIndex)) {
                    int idx = Integer.parseInt(txtM_PersonalIndex.getText());
                    if (!(plans.get(idx) instanceof PersonalPlan)) {
                        showError("Load a Personal Plan first.");
                        return;
                    }
                    if (!validateInteger(txtM_PurchaseAmount, 1, 5000, "Purchase amount"))
                        return;

                    String res = ((PersonalPlan) plans.get(idx))
                            .purchaseAdditionalPrompts(Integer.parseInt(txtM_PurchaseAmount.getText()));
                    txtM_PersonalLog.append(res + "\n");
                    updateDashboardStats();
                }
            } else if (src == btnM_LoadPro) {
                if (validateIndex(txtM_ProIndex)) {
                    int idx = Integer.parseInt(txtM_ProIndex.getText());
                    if (plans.get(idx) instanceof ProPlan) {
                        updateProStats(idx);
                        txtM_ProLog.append("[LOAD] Pro Plan loaded.\n");
                        log("Pro Plan loaded at index " + idx);
                    } else {
                        showError("Index " + idx + " is NOT a Pro Plan.");
                    }
                }
            } else if (src == btnM_AddMember) {
                if (validateIndex(txtM_ProIndex)) {
                    int idx = Integer.parseInt(txtM_ProIndex.getText());
                    if (!(plans.get(idx) instanceof ProPlan)) {
                        showError("Load a Pro Plan first.");
                        return;
                    }
                    if (!validateMemberName(txtM_TeamMemberName))
                        return;

                    String res = ((ProPlan) plans.get(idx)).addTeamMember(txtM_TeamMemberName.getText());
                    txtM_ProLog.append(res + "\n");
                    updateProStats(idx);
                    updateDashboardStats();
                }
            } else if (src == btnM_RemoveMember) {
                if (validateIndex(txtM_ProIndex)) {
                    int idx = Integer.parseInt(txtM_ProIndex.getText());
                    if (!(plans.get(idx) instanceof ProPlan)) {
                        showError("Load a Pro Plan first.");
                        return;
                    }
                    if (!validateMemberName(txtM_TeamMemberName))
                        return;

                    String res = ((ProPlan) plans.get(idx)).removeTeamMember(txtM_TeamMemberName.getText());
                    txtM_ProLog.append(res + "\n");
                    updateProStats(idx);
                    updateDashboardStats();
                }
            } else if (src == btnExport)
                handleExport();
            else if (src == btnLoad)
                handleLoad();
            else if (src == btnClear) {
                clearFields(this);
                log("Fields Cleared.");
            }
        } catch (IllegalArgumentException iae) {
            showError("Logic Error: " + iae.getMessage());
        } catch (Exception ex) {
            showError("System Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void handleExport() {
        if (plans.isEmpty()) {
            showError("No plans to export.");
            return;
        }
        File f = new File("plans.txt");
        try (PrintWriter w = new PrintWriter(new FileWriter(f))) {
            log("Writing to " + f.getAbsolutePath());
            for (AIModel m : plans) {
                if (m instanceof PersonalPlan) {
                    PersonalPlan p = (PersonalPlan) m;
                    w.println("Personal," + p.getModelName() + "," + p.getPrice() + "," + p.getParameterCount() + ","
                            + p.getContextWindow() + "," + p.getRemainingPrompts());
                } else {
                    ProPlan p = (ProPlan) m;
                    w.println("Pro," + p.getModelName() + "," + p.getPrice() + "," + p.getParameterCount() + ","
                            + p.getContextWindow() + "," + p.getMaxSlots());
                }
            }
            w.flush();
            JOptionPane.showMessageDialog(this, "Data exported successfully.");
        } catch (IOException e) {
            showError("File Write Error: " + e.getMessage());
        }
    }

    private void handleLoad() {
        File f = new File("plans.txt");
        if (!f.exists()) {
            showError("No file found to load.");
            return;
        }
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            plans.clear();
            String l;
            while ((l = r.readLine()) != null) {
                String[] d = l.split(",");
                if (d.length == 6) {
                    try {
                        if (d[0].equals("Personal"))
                            plans.add(new PersonalPlan(d[1], Double.parseDouble(d[2]), Integer.parseInt(d[3]), d[4],
                                    Integer.parseInt(d[5])));
                        else if (d[0].equals("Pro"))
                            plans.add(new ProPlan(d[1], Double.parseDouble(d[2]), Integer.parseInt(d[3]), d[4],
                                    Integer.parseInt(d[5])));
                    } catch (Exception px) {
                        log("[ LOAD WARN ] Skipping invalid line: " + l);
                    }
                }
            }
            updateDashboardStats();
            JOptionPane.showMessageDialog(this, "Loaded " + plans.size() + " plans.");
        } catch (IOException e) {
            showError("Load Error: " + e.getMessage());
        }
    }

    private void updateProStats(int index) {
        if (index >= 0 && index < plans.size() && plans.get(index) instanceof ProPlan) {
            ProPlan p = (ProPlan) plans.get(index);
            lblM_ProStats_Available.setText(String.valueOf(p.getAvailableSlots()));
            lblM_ProStats_Total.setText(String.valueOf(p.getMaxSlots()));
            lblM_ProStats_Count.setText(String.valueOf(p.getMaxSlots() - p.getAvailableSlots()));

            if (p.getAvailableSlots() == 0) {
                lblM_ProStats_Status.setText("FULL");
                lblM_ProStats_Status.setForeground(Color.RED);
            } else {
                lblM_ProStats_Status.setText("ACTIVE");
                lblM_ProStats_Status.setForeground(new Color(0, 153, 51));
            }
        }
    }

    private void updateDashboardStats() {
        int personal = 0, pro = 0;
        for (AIModel m : plans) {
            if (m instanceof PersonalPlan)
                personal++;
            else
                pro++;
        }
        lblTotalPlans.setText("Total: " + plans.size());
        lblTotalPersonal.setText("Personal: " + personal);
        lblTotalPro.setText("Pro: " + pro);
    }

    private void clearFields(Container c) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JTextField)
                ((JTextField) comp).setText("");
            else if (comp instanceof Container)
                clearFields((Container) comp);
        }
    }

    private void log(String s) {
        systemLog.append(s + "\n");
    }

    private void logSuccess(String s, int i) {
        log("[ SUCCESS ] " + s + " (Idx " + i + ")");
        JOptionPane.showMessageDialog(this, s);
        updateDashboardStats();
    }

    private void showError(String s) {
        log("[ ERROR ] " + s);
        JOptionPane.showMessageDialog(this, s, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SubscriptionGUI::new);
    }
}
