import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.io.*;

/**
 * The SubscriptionGUI class provides a professional, strictly separated
 * multi-page interface.
 * 
 * NAVIGATION STRUCTURE:
 * 1. Dashboard
 * 2. Personal Plan (Creation)
 * 3. Pro Plan (Creation)
 * 4. Manage Plans (Operations)
 * 5. File & System
 */
public class SubscriptionGUI extends JFrame implements ActionListener {
    // Data Structure
    private ArrayList<AIModel> plans;

    // Layout Management
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JLabel lblIndexRange; // Promoted to class level for dynamic updates

    // --- PERSONAL PAGE COMPONENTS ---
    private JTextField txtP_Name, txtP_Price, txtP_Params, txtP_Context, txtP_Quota;
    private JButton btnAddPersonal;

    // --- PRO PAGE COMPONENTS ---
    private JTextField txtPro_Name, txtPro_Price, txtPro_Params, txtPro_Context, txtPro_Slots;
    private JButton btnAddPro;

    // --- MANAGE PAGE COMPONENTS ---
    private JTextField txtIndexInput;
    private JTextField txtPromptText, txtResponseLength, txtPurchaseAmount;
    private JTextField txtTeamMemberName;
    private JButton btnCheckType, btnDisplayAll, btnGivePrompt, btnPurchasePrompts;
    private JButton btnAddMember, btnRemoveMember;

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
        setSize(1250, 850);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // 1. Navigation Panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        navPanel.setBackground(new Color(245, 245, 245));
        navPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        navPanel.add(createNavButton("Dashboard"));
        navPanel.add(createNavButton("Personal Plan"));
        navPanel.add(createNavButton("Pro Plan"));
        navPanel.add(createNavButton("Manage Plans"));
        navPanel.add(createNavButton("File & System"));

        add(navPanel, BorderLayout.NORTH);

        // 2. Main Content
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        mainContentPanel.add(createDashboardPage(), "Dashboard");
        mainContentPanel.add(createPersonalPage(), "Personal Plan");
        mainContentPanel.add(createProPage(), "Pro Plan");
        mainContentPanel.add(createManagePage(), "Manage Plans");
        mainContentPanel.add(createSystemPage(), "File & System");

        add(mainContentPanel, BorderLayout.CENTER);

        // 3. System Log
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        logPanel.setPreferredSize(new Dimension(1100, 160));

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
        btn.setPreferredSize(new Dimension(150, 40));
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

    // =========================================================================
    // PAGE 1: DASHBOARD
    // =========================================================================
    private JPanel createDashboardPage() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 30, 30));
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel statsPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "System Overview",
                TitledBorder.CENTER, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 18)));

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
                "  3. Manage Plans: Perform operations on created plans.\n" +
                "  4. File & System: Save/Load data.");
        guide.setFont(new Font("SansSerif", Font.ITALIC, 14));
        guide.setEditable(false);
        guide.setBackground(new Color(240, 240, 240));
        guide.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(guide);

        return panel;
    }

    // =========================================================================
    // PAGE 2: PERSONAL PLAN CREATION
    // =========================================================================
    private JPanel createPersonalPage() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(50, 150, 50, 150));

        JLabel title = new JLabel("Create New Personal Plan", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Plan Configuration"));

        txtP_Name = new JTextField();
        txtP_Price = new JTextField();
        txtP_Params = new JTextField();
        txtP_Context = new JTextField();
        txtP_Quota = new JTextField();
        btnAddPersonal = createActionButton("Add Personal Plan");

        addFormField(formPanel, "Model Name:", txtP_Name, "2-50 chars", 0);
        addFormField(formPanel, "Price (1L):", txtP_Price, "0.1 - 100k", 1);
        addFormField(formPanel, "Params (B):", txtP_Params, "1 - 10k", 2);
        addFormField(formPanel, "Context:", txtP_Context, "e.g. 8K, 32K", 3);
        addFormField(formPanel, "Initial Quota:", txtP_Quota, "1 - 10k prompts", 4);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        formPanel.add(btnAddPersonal, gbc);

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // PAGE 3: PRO PLAN CREATION
    // =========================================================================
    private JPanel createProPage() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(50, 150, 50, 150));

        JLabel title = new JLabel("Create New Pro Plan", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Plan Configuration"));

        txtPro_Name = new JTextField();
        txtPro_Price = new JTextField();
        txtPro_Params = new JTextField();
        txtPro_Context = new JTextField();
        txtPro_Slots = new JTextField();
        btnAddPro = createActionButton("Add Pro Plan");

        addFormField(formPanel, "Model Name:", txtPro_Name, "2-50 chars", 0);
        addFormField(formPanel, "Price (1L):", txtPro_Price, "0.1 - 100k", 1);
        addFormField(formPanel, "Params (B):", txtPro_Params, "1 - 10k", 2);
        addFormField(formPanel, "Context:", txtPro_Context, "e.g. 8K, 32K", 3);
        addFormField(formPanel, "Initial Slots:", txtPro_Slots, "1 - 100 slots", 4);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        formPanel.add(btnAddPro, gbc);

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // PAGE 4: MANAGE PLANS (CLEAN & NEUTRAL STYLE)
    // =========================================================================
    private JPanel createManagePage() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Selector Panel (Top)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.setBorder(BorderFactory.createTitledBorder("Select Target Plan"));

        txtIndexInput = new JTextField(5);
        btnCheckType = createActionButton("Check Type");
        btnDisplayAll = createActionButton("Display All");
        lblIndexRange = new JLabel("Index (0 - 0):"); // Dynamic label

        topPanel.add(lblIndexRange);
        topPanel.add(txtIndexInput);
        topPanel.add(btnCheckType);
        topPanel.add(btnDisplayAll);

        // 2. Personal Operations (Left - Standard Swing Style)
        JPanel pOps = new JPanel(new GridBagLayout());
        pOps.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), // Standard border style
                "Personal Operations"));

        txtPromptText = new JTextField();
        txtResponseLength = new JTextField();
        txtPurchaseAmount = new JTextField();
        btnGivePrompt = createActionButton("Give Prompt");
        btnPurchasePrompts = createActionButton("Purchase Prompts");

        // Using standard helpers for consistent look
        // We restore the helper methods for inputs below fields as requested initially
        // but without colored backgrounds
        addValidManageField(pOps, "Prompt Text:", txtPromptText, "Max 200 characters", 0);
        addValidManageField(pOps, "Response Len:", txtResponseLength, "1 to 8192", 1);
        addValidManageButton(pOps, btnGivePrompt, 2);

        // Spacer
        GridBagConstraints gbcSpacer = new GridBagConstraints();
        gbcSpacer.gridx = 0;
        gbcSpacer.gridy = 3;
        gbcSpacer.insets = new Insets(15, 0, 15, 0);
        pOps.add(Box.createVerticalStrut(20), gbcSpacer);

        addValidManageField(pOps, "Purchase Amt:", txtPurchaseAmount, "1 to 5000", 4);
        addValidManageButton(pOps, btnPurchasePrompts, 5);

        // 3. Pro Operations (Right - Standard Swing Style)
        JPanel proOps = new JPanel(new GridBagLayout());
        proOps.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), // Standard border style
                "Pro Operations"));

        txtTeamMemberName = new JTextField();
        btnAddMember = createActionButton("Add Member");
        btnRemoveMember = createActionButton("Remove Member");

        addValidManageField(proOps, "Member Name:", txtTeamMemberName, "Letters only (2-40 chars)", 0);
        addValidManageButton(proOps, btnAddMember, 1);
        addValidManageButton(proOps, btnRemoveMember, 2);

        // Push components to top
        GridBagConstraints gbcPush = new GridBagConstraints();
        gbcPush.gridx = 0;
        gbcPush.gridy = 10;
        gbcPush.weighty = 1.0;
        proOps.add(Box.createVerticalGlue(), gbcPush);

        // 4. Split Pane (Neutral)
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pOps, proOps);
        split.setResizeWeight(0.5);
        split.setDividerLocation(600);
        split.setBorder(null);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void addValidManageField(JPanel p, String lbl, JTextField txt, String hint, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 0, 10);

        // Label
        gbc.gridx = 0;
        gbc.gridy = y * 3;
        gbc.weightx = 0;
        p.add(new JLabel(lbl), gbc);

        // Field
        gbc.gridx = 0;
        gbc.gridy = y * 3 + 1;
        gbc.weightx = 1.0;
        txt.setPreferredSize(new Dimension(200, 30));
        p.add(txt, gbc);

        // Hint
        gbc.gridx = 0;
        gbc.gridy = y * 3 + 2;
        gbc.insets = new Insets(0, 10, 15, 10);
        JLabel h = new JLabel(hint);
        h.setFont(new Font("SansSerif", Font.PLAIN, 10));
        h.setForeground(Color.GRAY);
        p.add(h, gbc);
    }

    private void addValidManageButton(JPanel p, JButton btn, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 15, 10); // Standard padding for buttons
        gbc.gridx = 0;
        gbc.gridy = y * 3;
        p.add(btn, gbc);
    }

    // =========================================================================
    // PAGE 5: SYSTEM
    // =========================================================================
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

    // =========================================================================
    // HELPERS
    // =========================================================================
    private void addFormField(JPanel p, String lbl, JTextField txt, String hint, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 0, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = y * 2;
        gbc.weightx = 0;
        p.add(new JLabel(lbl), gbc);

        txt.setPreferredSize(new Dimension(150, 30));
        gbc.gridx = 1;
        gbc.weightx = 1;
        p.add(txt, gbc);

        JLabel h = new JLabel(hint);
        h.setForeground(Color.GRAY);
        h.setFont(new Font("SansSerif", Font.PLAIN, 10));
        gbc.gridy = y * 2 + 1;
        gbc.insets = new Insets(0, 5, 10, 5);
        p.add(h, gbc);
    }

    private void addComponentRow(JPanel p, Component c, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = y * 2;
        gbc.gridwidth = 2;
        p.add(c, gbc);
    }

    // =========================================================================
    // LOGIC
    // =========================================================================
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        try {
            // PERSONAL CREATION
            if (src == btnAddPersonal) {
                // Defensive constructor will throw IllegalArgumentException if invalid
                AIModel m = new PersonalPlan(
                        txtP_Name.getText(),
                        Double.parseDouble(txtP_Price.getText()),
                        Integer.parseInt(txtP_Params.getText()),
                        txtP_Context.getText(),
                        Integer.parseInt(txtP_Quota.getText()));
                plans.add(m);
                logSuccess("Personal Plan Added", plans.size() - 1);
            }

            // PRO CREATION
            else if (src == btnAddPro) {
                AIModel m = new ProPlan(
                        txtPro_Name.getText(),
                        Double.parseDouble(txtPro_Price.getText()),
                        Integer.parseInt(txtPro_Params.getText()),
                        txtPro_Context.getText(),
                        Integer.parseInt(txtPro_Slots.getText()));
                plans.add(m);
                logSuccess("Pro Plan Added", plans.size() - 1);
            }

            // MANAGE OPERATIONS
            else if (src == btnGivePrompt) {
                processPersonalOp(idx -> {
                    String t = txtPromptText.getText();
                    int l = Integer.parseInt(txtResponseLength.getText());
                    // makePrompt now throws if invalid, returns string if OK
                    return ((PersonalPlan) plans.get(idx)).makePrompt(t, l);
                });
            } else if (src == btnPurchasePrompts) {
                processPersonalOp(idx -> {
                    int a = Integer.parseInt(txtPurchaseAmount.getText());
                    return ((PersonalPlan) plans.get(idx)).purchaseAdditionalPrompts(a);
                });
            } else if (src == btnAddMember) {
                processProOp(idx -> {
                    String n = txtTeamMemberName.getText();
                    return ((ProPlan) plans.get(idx)).addTeamMember(n);
                });
            } else if (src == btnRemoveMember) {
                processProOp(idx -> {
                    String n = txtTeamMemberName.getText();
                    return ((ProPlan) plans.get(idx)).removeTeamMember(n);
                });
            } else if (src == btnCheckType) {
                int idx = getValidIndex();
                if (idx != -1) {
                    String type = (plans.get(idx) instanceof PersonalPlan) ? "Personal Plan" : "Pro Plan";
                    log("[ CHECK ] Index: " + idx + " Type: " + type);
                    JOptionPane.showMessageDialog(this, "Plan Type: " + type);
                }
            }

            // SYSTEM
            else if (src == btnExport)
                handleExport();
            else if (src == btnLoad)
                handleLoad();
            else if (src == btnDisplayAll)
                handleDisplay();
            else if (src == btnClear) {
                clearFields(this);
                log("Fields Cleared.");
            }

        } catch (NumberFormatException nfe) {
            showError("Please enter valid numeric values for Price, Params, Quota, etc.");
        } catch (IllegalArgumentException iae) {
            showError(iae.getMessage());
        } catch (Exception ex) {
            showError("System Error: " + ex.getMessage());
        }
    }

    interface PlanAction {
        String run(int idx) throws Exception;
    }

    private void processPersonalOp(PlanAction action) {
        int idx = getValidIndex();
        if (idx != -1 && plans.get(idx) instanceof PersonalPlan) {
            try {
                String res = action.run(idx);
                // The method might return an error string like "Error: ..."
                if (res.startsWith("Error"))
                    showError(res);
                else {
                    log("[ SUCCESS ] " + res);
                    JOptionPane.showMessageDialog(this, res);
                    updateDashboardStats();
                }
            } catch (Exception e) {
                showError(e.getMessage());
            }
        } else if (idx != -1)
            showError("Not a Personal Plan");
    }

    private void processProOp(PlanAction action) {
        int idx = getValidIndex();
        if (idx != -1 && plans.get(idx) instanceof ProPlan) {
            try {
                String res = action.run(idx);
                if (res.startsWith("Error"))
                    showError(res);
                else {
                    log("[ SUCCESS ] " + res);
                    JOptionPane.showMessageDialog(this, res);
                    updateDashboardStats();
                }
            } catch (Exception e) {
                showError(e.getMessage());
            }
        } else if (idx != -1)
            showError("Not a Pro Plan");
    }

    private void handleExport() {
        if (plans.isEmpty()) {
            showError("No plans");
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
                    // Note: Exporting slots vs members logic might need refinement for full load
                    // back
                    // For now keeping simple numeric export as per likely requirements
                    w.println("Pro," + p.getModelName() + "," + p.getPrice() + "," + p.getParameterCount() + ","
                            + p.getContextWindow() + "," + p.getMaxSlots());
                }
            }
            w.flush();
            if (f.exists() && f.length() > 0)
                JOptionPane.showMessageDialog(this, "Saved to:\n" + f.getAbsolutePath());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void handleLoad() {
        File f = new File("plans.txt");
        if (!f.exists()) {
            showError("File not found");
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
                        else
                            plans.add(new ProPlan(d[1], Double.parseDouble(d[2]), Integer.parseInt(d[3]), d[4],
                                    Integer.parseInt(d[5])));
                    } catch (Exception px) {
                        log("[ LOAD WARN ] Skipping invalid line: " + l);
                    }
                }
            }
            updateDashboardStats();
            JOptionPane.showMessageDialog(this, "Loaded " + plans.size() + " plans");
        } catch (Exception e) {
            showError("Load Error");
        }
    }

    private void handleDisplay() {
        systemLog.setText("");
        for (int i = 0; i < plans.size(); i++) {
            log("Index " + i + ": " + plans.get(i).display());
        }
    }

    private int getValidIndex() {
        try {
            int i = Integer.parseInt(txtIndexInput.getText());
            if (i < 0 || i >= plans.size())
                throw new Exception();
            return i;
        } catch (Exception e) {
            showError("Invalid Index (0 - " + Math.max(0, plans.size() - 1) + ")");
            return -1;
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

        // Update Dynamic Index Range Label
        if (lblIndexRange != null) {
            int maxIdx = Math.max(0, plans.size() - 1);
            lblIndexRange.setText("Index (0 - " + maxIdx + "):");
        }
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
        JOptionPane.showMessageDialog(this, s, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SubscriptionGUI::new);
    }
}
