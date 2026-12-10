package GUI;

import composite.AcademicUnit;
import composite.UniversityComponent;
import export.CsvExport;
import export.JsonExport;
import facade.UniAccountsFacade;
import models.StudentAccount;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class mainFrame extends JFrame {

    private final UniAccountsFacade facade;

    // بطاقات الإحصائيات العلوية
    private JLabel lblTotal, lblActive, lblPending, lblSuspended;

    // حقول إنشاء الطالب
    private JTextField txtId, txtName, txtEmail, txtLevel, txtMajor, txtPhone;
    private JSpinner spnCourseCount;
    private JPanel coursesContainerPanel;
    private final List<JTextField> dynamicCourseFields = new ArrayList<>();

    // جدول الطلبة المختصر (ID, الاسم, المستوى)
    private JTable accountsTable;
    private DefaultTableModel tableModel;

    // مكونات الهيكل الإداري (Composite)
    private AcademicUnit rootUniversity;
    private JTree hierarchyTree;
    private DefaultTreeModel treeModel;
    private JLabel lblUnitCount;

    // سجل الأحداث المباشر (Observer)
    private JTextArea txtActivityLog;

    public mainFrame() {
        this.facade = new UniAccountsFacade();
        setupLookAndFeel();
        initFrame();
        initComponents();
        refreshAllData();
    }

    private void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    private void initFrame() {
        setTitle("UniAccounts — نظام تسيير الحسابات الجامعية");
        setSize(1180, 740);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void initComponents() {
        add(createHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("1. الحسابات والمواد ", createAccountsTab());
        tabbedPane.addTab("2. الهيكل الإداري", createCompositeTab());
        tabbedPane.addTab("3. الاستيراد والتصدير", createIntegrationTab());
        add(tabbedPane, BorderLayout.CENTER);

        add(createLogPanel(), BorderLayout.SOUTH);
    }

    // ==================== الشريط العلوي ====================
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBackground(new Color(30, 41, 59));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("UniAccounts Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        statsPanel.setOpaque(false);

        lblTotal = createStatBadge("الإجمالي: 0", new Color(59, 130, 246));
        lblActive = createStatBadge("مفعّل: 0", new Color(34, 197, 94));
        lblPending = createStatBadge("قيد الانتظار: 0", new Color(234, 179, 8));
        lblSuspended = createStatBadge("معلّق: 0", new Color(239, 68, 68));

        statsPanel.add(lblTotal);
        statsPanel.add(lblActive);
        statsPanel.add(lblPending);
        statsPanel.add(lblSuspended);

        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    private JLabel createStatBadge(String text, Color bgColor) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(bgColor);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setBorder(new EmptyBorder(6, 14, 6, 14));
        return lbl;
    }

    // ==================== التبويب 1: الحسابات والمواد ====================
    private JPanel createAccountsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- لوحة الإدخال اليسرى مع تمرير (Scroll) لدعم الخانات الديناميكية ---
        JPanel formContent = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtId = new JTextField();
        txtName = new JTextField();
        txtEmail = new JTextField();
        txtPhone = new JTextField();
        txtLevel = new JTextField("L3");
        txtMajor = new JTextField("إعلام آلي");

        addFormField(formContent, gbc, 0, "رقم التسجيل (ID):", txtId);
        addFormField(formContent, gbc, 1, "الاسم الكامل:", txtName);
        addFormField(formContent, gbc, 2, "البريد الإلكتروني:", txtEmail);
        addFormField(formContent, gbc, 3, "رقم الهاتف:", txtPhone);
        addFormField(formContent, gbc, 4, "المستوى الدراسي:", txtLevel);
        addFormField(formContent, gbc, 5, "التخصص:", txtMajor);

        // --- قسم تحديد عدد المواد وتوليد خاناتها تلقائياً ---
        JPanel courseCountRow = new JPanel(new BorderLayout(8, 0));
        courseCountRow.add(new JLabel("كم مادة لدى الطالب؟"), BorderLayout.WEST);
        spnCourseCount = new JSpinner(new SpinnerNumberModel(0, 0, 15, 1));
        spnCourseCount.addChangeListener(e -> generateCourseFields((int) spnCourseCount.getValue()));
        courseCountRow.add(spnCourseCount, BorderLayout.CENTER);

        gbc.gridy = 12;
        formContent.add(courseCountRow, gbc);

        // الحاوية التي ستظهر فيها خانات المواد بعدد الرقم المختار
        coursesContainerPanel = new JPanel();
        coursesContainerPanel.setLayout(new BoxLayout(coursesContainerPanel, BoxLayout.Y_AXIS));
        gbc.gridy = 13;
        formContent.add(coursesContainerPanel, gbc);

        JButton btnCreate = styledButton("إنشاء حساب (Builder)", new Color(37, 99, 235));
        btnCreate.addActionListener(e -> handleCreateAccount());

        JButton btnClone = styledButton("استنساخ المحدد (Prototype)", new Color(13, 148, 136));
        btnClone.addActionListener(e -> handleCloneSelected());

        gbc.gridy = 14; formContent.add(btnCreate, gbc);
        gbc.gridy = 15; formContent.add(btnClone, gbc);

        JScrollPane leftScroll = new JScrollPane(formContent);
        leftScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "إنشاء أو استنساخ حساب",
                TitledBorder.RIGHT, TitledBorder.TOP));
        leftScroll.setPreferredSize(new Dimension(340, 0));
        leftScroll.getVerticalScrollBar().setUnitIncrement(14);

        panel.add(leftScroll, BorderLayout.WEST);

        // --- لوحة الجدول المختصر (ID، الاسم، المستوى فقط) ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        JLabel hintLabel = new JLabel("💡 تلميح: اضغط مرتين (Double-Click) على أي طالب في القائمة لعرض جميع تفاصيله ومواده وخدماته.");
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(71, 85, 105));
        rightPanel.add(hintLabel, BorderLayout.NORTH);

        // 3 أعمدة فقط حسب طلبك
        String[] columns = {"ID", "الاسم الكامل", "المستوى"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        accountsTable = new JTable(tableModel);
        accountsTable.setRowHeight(28);
        accountsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // مستمع النقر المزدوج لعرض باقي التفاصيل
        accountsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && accountsTable.getSelectedRow() != -1) {
                    String selectedId = tableModel.getValueAt(accountsTable.getSelectedRow(), 0).toString();
                    showStudentDetailsDialog(selectedId);
                }
            }
        });

        rightPanel.add(new JScrollPane(accountsTable), BorderLayout.CENTER);

        // --- شريط الأزرار السفلي للجدول ---
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        actionBar.setBorder(BorderFactory.createTitledBorder("عمليات على الحساب المحدد"));

        JButton btnEdit = styledButton("تعديل المعلومات", new Color(2, 132, 199));
        JButton btnActivate = styledButton("تفعيل", new Color(22, 163, 74));
        JButton btnSuspend = styledButton("تعليق", new Color(217, 119, 6));
        JButton btnClose = styledButton("إغلاق نهائي", new Color(220, 38, 38));
        JButton btnAddService = styledButton("+ خدمة (Decorator)", new Color(124, 58, 237));
        JButton btnDelete = styledButton("حذف الطالب", new Color(153, 27, 27));

        btnDelete.addActionListener(e -> handleDeleteStudent());
        btnEdit.addActionListener(e -> handleEditStudent());
        btnActivate.addActionListener(e -> handleChangeState("ACTIVE"));
        btnSuspend.addActionListener(e -> handleChangeState("SUSPENDED"));
        btnClose.addActionListener(e -> handleChangeState("CLOSED"));
        btnAddService.addActionListener(e -> handleAddDynamicService());
        
        actionBar.add(btnDelete);
        actionBar.add(btnEdit);
        actionBar.add(btnActivate);
        actionBar.add(btnSuspend);
        actionBar.add(btnClose);
        actionBar.add(btnAddService);

        rightPanel.add(actionBar, BorderLayout.SOUTH);
        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    // توليد خانات المواد ديناميكياً بعدد الرقم الذي أدخله المستخدم
    private void generateCourseFields(int count) {
        coursesContainerPanel.removeAll();
        dynamicCourseFields.clear();

        for (int i = 1; i <= count; i++) {
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel lbl = new JLabel("المادة " + i + ":");
            lbl.setPreferredSize(new Dimension(65, 24));
            JTextField field = new JTextField();

            row.add(lbl, BorderLayout.WEST);
            row.add(field, BorderLayout.CENTER);

            coursesContainerPanel.add(row);
            dynamicCourseFields.add(field);
        }

        coursesContainerPanel.revalidate();
        coursesContainerPanel.repaint();
    }

    // نافذة عرض باقي تفاصيل الطالب عند النقر المزدوج
    private void showStudentDetailsDialog(String id) {
        StudentAccount acc = facade.getStudent(id);
        if (acc == null) return;

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addDetailRow(detailsPanel, gbc, 0, "رقم التسجيل (ID):", acc.getid());
        addDetailRow(detailsPanel, gbc, 1, "الاسم الكامل:", acc.getfullName());
        addDetailRow(detailsPanel, gbc, 2, "البريد الإلكتروني:", acc.getemail());
        addDetailRow(detailsPanel, gbc, 3, "رقم الهاتف:", (acc.getphone() != null && !acc.getphone().isEmpty()) ? acc.getphone() : "غير مسجل");
        addDetailRow(detailsPanel, gbc, 4, "المستوى الدراسي:", acc.getlevel());
        addDetailRow(detailsPanel, gbc, 5, "التخصص:", acc.getmajor());
        addDetailRow(detailsPanel, gbc, 6, "حالة الحساب (State):", acc.getStatu());

        // تنسيق قائمة المواد
        List<String> courses = acc.getcourses();
        String coursesText = (courses == null || courses.isEmpty())
                ? "لا توجد مواد مسجلة"
                : String.join("  |  ", courses);
        addDetailRow(detailsPanel, gbc, 7, "المواد المسجلة (" + (courses != null ? courses.size() : 0) + "):", coursesText);

        // الخدمات المفعلة عبر Decorator
        addDetailRow(detailsPanel, gbc, 8, "الخدمات الجامعية:", acc.getServicesDescription());

        JOptionPane.showMessageDialog(
                this,
                detailsPanel,
                "التفاصيل الكاملة للطالب: " + acc.getfullName(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String title, String value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitle.setForeground(new Color(30, 41, 59));
        panel.add(lblTitle, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(lblValue, gbc);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridy = row * 2;
        panel.add(new JLabel(label), gbc);
        gbc.gridy = row * 2 + 1;
        panel.add(field, gbc);
    }

    // ==================== التبويب 2: الهيكل الإداري (Composite) ====================
    private JPanel createCompositeTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        rootUniversity = new AcademicUnit("الجامعة", "جامعة الشهيد حمه لخضر");
        AcademicUnit techFaculty = new AcademicUnit("كلية", "كلية التكنولوجيا");
        AcademicUnit csDept = new AcademicUnit("قسم", "قسم الإعلام الآلي");
        AcademicUnit group1 = new AcademicUnit("فوج", "فوج 01 - L3");

        csDept.Add(group1);
        techFaculty.Add(csDept);
        rootUniversity.Add(techFaculty);

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(rootUniversity);
        DefaultMutableTreeNode facNode = new DefaultMutableTreeNode(techFaculty);
        DefaultMutableTreeNode deptNode = new DefaultMutableTreeNode(csDept);
        DefaultMutableTreeNode grpNode = new DefaultMutableTreeNode(group1);

        deptNode.add(grpNode);
        facNode.add(deptNode);
        rootNode.add(facNode);

        treeModel = new DefaultTreeModel(rootNode);
        hierarchyTree = new JTree(treeModel);
        hierarchyTree.setFont(new Font("SansSerif", Font.PLAIN, 14));

        lblUnitCount = new JLabel("اختر أي عقدة في الشجرة لحساب عدد الطلبة التابعين لها تلقائياً (Composite)");
        lblUnitCount.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblUnitCount.setBorder(new EmptyBorder(8, 8, 8, 8));

        hierarchyTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode selected = (DefaultMutableTreeNode) hierarchyTree.getLastSelectedPathComponent();
            if (selected != null && selected.getUserObject() instanceof UniversityComponent comp) {
                lblUnitCount.setText("المحدد: " + comp.getName() + " | إجمالي الحسابات بداخله: " + comp.getAccountCount());
            }
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnAddUnit = styledButton("+ إضافة وحدة فرعية", new Color(37, 99, 235));
        JButton btnAssignStudent = styledButton("+ إلحاق طالب بالوحدة المحددة", new Color(22, 163, 74));

        btnAddUnit.addActionListener(e -> handleAddSubUnit());
        btnAssignStudent.addActionListener(e -> handleAssignStudentToTree());

        controls.add(btnAddUnit);
        controls.add(btnAssignStudent);

        panel.add(lblUnitCount, BorderLayout.NORTH);
        panel.add(new JScrollPane(hierarchyTree), BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== التبويب 3: الاستيراد والتصدير ====================
    private JPanel createIntegrationTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel adapterCard = new JPanel(new BorderLayout(10, 10));
        adapterCard.setBorder(BorderFactory.createTitledBorder("1. استيراد البيانات من النظام القديم (Adapter Pattern)"));
        JTextArea adapterDesc = new JTextArea(
                "يقوم المحوّل (LegacySystemAdapter) بقراءة السجلات النصية الخام من النظام القديم، " +
                "ومعالجة البريد الإلكتروني المفقود، وتجاهل الأرقام المكررة تلقائياً."
        );
        adapterDesc.setWrapStyleWord(true);
        adapterDesc.setLineWrap(true);
        adapterDesc.setEditable(false);
        adapterDesc.setOpaque(false);

        JButton btnImport = styledButton("تشغيل الاستيراد من LegacySystem", new Color(13, 148, 136));
        btnImport.addActionListener(e -> {
            int count = facade.importLegacyStudents();
            refreshAllData();
            log("Adapter: تم استيراد " + count + " حساب(ات) جديدة.");
            JOptionPane.showMessageDialog(this, "تم استيراد " + count + " طالب جديد بنجاح!");
        });

        adapterCard.add(adapterDesc, BorderLayout.CENTER);
        adapterCard.add(btnImport, BorderLayout.SOUTH);

        JPanel strategyCard = new JPanel(new BorderLayout(10, 10));
        strategyCard.setBorder(BorderFactory.createTitledBorder("2. تصدير الحسابات (Strategy Pattern)"));
        JComboBox<String> cmbFormat = new JComboBox<>(new String[]{"CSV", "JSON"});

        JButton btnExport = styledButton("اختيار ملف وتصدير البيانات", new Color(37, 99, 235));
        btnExport.addActionListener(e -> {
            boolean isJson = cmbFormat.getSelectedIndex() == 1;
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(isJson ? "uni_accounts.json" : "uni_accounts.csv"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    facade.exportAccounts(isJson ? new JsonExport() : new CsvExport(), chooser.getSelectedFile());
                    log("Strategy: تم تصدير البيانات بصيغة " + (isJson ? "JSON" : "CSV"));
                    JOptionPane.showMessageDialog(this, "تم التصدير بنجاح!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "خطأ أثناء التصدير: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel strategyTop = new JPanel(new BorderLayout(5, 5));
        strategyTop.add(new JLabel("اختر استراتيجية التصدير:"), BorderLayout.NORTH);
        strategyTop.add(cmbFormat, BorderLayout.CENTER);

        strategyCard.add(strategyTop, BorderLayout.NORTH);
        strategyCard.add(btnExport, BorderLayout.SOUTH);

        panel.add(adapterCard);
        panel.add(strategyCard);
        return panel;
    }

    // ==================== السجل السفلي ====================
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("سجل العمليات المباشر (Observer & AuditLogger)"));
        txtActivityLog = new JTextArea(4, 50);
        txtActivityLog.setEditable(false);
        txtActivityLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(txtActivityLog), BorderLayout.CENTER);
        return panel;
    }

    // ==================== معالجات الأحداث ====================
    private void handleCreateAccount() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String level = txtLevel.getText().trim();
        String major = txtMajor.getText().trim();

        if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى ملء الرقم والاسم والبريد الإلكتروني.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        
        // جمع أسماء المواد من الخانات الديناميكية المتولدة
        List<String> enteredCourses = new ArrayList<>();
        for (JTextField courseField : dynamicCourseFields) {
            String courseName = courseField.getText().trim();
            if (!courseName.isEmpty()) {
                enteredCourses.add(courseName);
            }
        }

        try {
            boolean created = facade.createStudent(id, name, email, level, major, phone, enteredCourses);
            if (created) {
                log("Builder: تم إنشاء حساب الطالب " + name + " مع " + enteredCourses.size() + " مادة.");
                clearForm();
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "رقم التسجيل موجود مسبقاً أو حدث خطأ في قاعدة البيانات!", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "بيانات غير صالحة", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
    String id = getSelectedStudentId();
    if (id == null) return;

    StudentAccount acc = facade.getStudent(id);
    if (acc == null) return;

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "هل أنت متأكد من حذف حساب الطالب:\n" + acc.getfullName() + " (" + id + ") نهائياً؟",
            "تأكيد الحذف",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirm == JOptionPane.YES_OPTION) {
        if (facade.deleteStudent(id)) {
            log("Delete + SQLite: تم حذف حساب الطالب [" + id + "] نهائياً.");
            refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "فشل حذف الطالب من قاعدة البيانات.", "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    private void handleEditStudent() {
        String id = getSelectedStudentId();
        if (id == null) return;

        StudentAccount acc = facade.getStudent(id);
        if (acc == null) return;

        JTextField editId = new JTextField(acc.getid());
        editId.setEditable(false);
        JTextField editName = new JTextField(acc.getfullName());
        editName.setText(acc.getfullName());
        JTextField editEmail = new JTextField(acc.getemail());
        JTextField editPhone = new JTextField(acc.getphone() != null ? acc.getphone() : "");
        JTextField editLevel = new JTextField(acc.getlevel());
        JTextField editMajor = new JTextField(acc.getmajor());

        // قائمة المواد الحالية للطالب
        List<String> existingCourses = acc.getcourses();
        List<JTextField> editCourseFields = new ArrayList<>();

        JPanel editCoursesContainer = new JPanel();
        editCoursesContainer.setLayout(new BoxLayout(editCoursesContainer, BoxLayout.Y_AXIS));

        JSpinner spnEditCourses = new JSpinner(new SpinnerNumberModel(existingCourses.size(), 0, 15, 1));

        // دالة مساعدة لتحديث خانات المواد مع الحفاظ على النصوص المكتوبة مسبقاً
        Runnable rebuildEditCourseFields = () -> {
            int targetCount = (int) spnEditCourses.getValue();
            List<String> currentValues = new ArrayList<>();
            for (JTextField f : editCourseFields) {
                currentValues.add(f.getText());
            }

            editCoursesContainer.removeAll();
            editCourseFields.clear();

            for (int i = 0; i < targetCount; i++) {
                JPanel row = new JPanel(new BorderLayout(6, 0));
                row.setBorder(new EmptyBorder(3, 0, 3, 0));
                JLabel lbl = new JLabel("المادة " + (i + 1) + ":");
                lbl.setPreferredSize(new Dimension(65, 24));

                // استرجاع الاسم القديم إذا كان موجوداً، أو ترك الخانة فارغة للمادة الجديدة
                String initialText = (i < currentValues.size()) ? currentValues.get(i) : "";
                JTextField field = new JTextField(initialText, 18);

                row.add(lbl, BorderLayout.WEST);
                row.add(field, BorderLayout.CENTER);
                editCoursesContainer.add(row);
                editCourseFields.add(field);
            }

            editCoursesContainer.revalidate();
            editCoursesContainer.repaint();

            // إعادة ضبط حجم نافذة الحوار تلقائياً لتناسب الخانات الجديدة
            Window window = SwingUtilities.getWindowAncestor(editCoursesContainer);
            if (window != null) {
                window.pack();
            }
        };

        // تعبئة الخانات الأولية بالمواد المحفوظة للطالب
        for (int i = 0; i < existingCourses.size(); i++) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setBorder(new EmptyBorder(3, 0, 3, 0));
        JLabel lbl = new JLabel("المادة " + (i + 1) + ":");
        lbl.setPreferredSize(new Dimension(65, 24));
        JTextField field = new JTextField(existingCourses.get(i), 18);

        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        editCoursesContainer.add(row);
        editCourseFields.add(field);
    }

    spnEditCourses.addChangeListener(e -> rebuildEditCourseFields.run());

    // تجميع عناصر نافذة التعديل
    JPanel mainEditPanel = new JPanel(new BorderLayout(10, 10));

    JPanel fieldsGrid = new JPanel(new GridLayout(0, 2, 8, 8));
    fieldsGrid.add(new JLabel("رقم التسجيل:")); fieldsGrid.add(editId);
    fieldsGrid.add(new JLabel("الاسم الكامل:")); fieldsGrid.add(editName);
    fieldsGrid.add(new JLabel("البريد الإلكتروني:")); fieldsGrid.add(editEmail);
    fieldsGrid.add(new JLabel("رقم الهاتف:")); fieldsGrid.add(editPhone);
    fieldsGrid.add(new JLabel("المستوى الدراسي:")); fieldsGrid.add(editLevel);
    fieldsGrid.add(new JLabel("التخصص:")); fieldsGrid.add(editMajor);
    fieldsGrid.add(new JLabel("عدد المواد:")); fieldsGrid.add(spnEditCourses);

    mainEditPanel.add(fieldsGrid, BorderLayout.NORTH);
    mainEditPanel.add(editCoursesContainer, BorderLayout.CENTER);

    int result = JOptionPane.showConfirmDialog(
            this, mainEditPanel, "تعديل بيانات ومواد الطالب: " + acc.getfullName(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {
        String newName = editName.getText().trim();
        String newEmail = editEmail.getText().trim();
        if (newName.isEmpty() || newEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "الاسم والبريد الإلكتروني حقول إجبارية!", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> updatedCourses = new ArrayList<>();
        for (JTextField field : editCourseFields) {
            String cName = field.getText().trim();
            if (!cName.isEmpty()) {
                updatedCourses.add(cName);
            }
        }

        boolean updated = facade.updateStudent(
                id, newName, newEmail,
                editLevel.getText().trim(),
                editMajor.getText().trim(),
                editPhone.getText().trim(),
                updatedCourses
        );

        if (updated) {
            log("Update: تم تعديل بيانات ومواد الطالب [" + id + "] (" + updatedCourses.size() + " مادة).");
            refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "فشل حفظ التعديلات في قاعدة البيانات.", "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    private void handleCloneSelected() {
        String selectedId = getSelectedStudentId();
        if (selectedId == null) return;

        StudentAccount template = facade.getStudent(selectedId);
        String newId = JOptionPane.showInputDialog(this, "أدخل رقم التسجيل الجديد للطالب المستنسخ:");
        if (newId == null || newId.trim().isEmpty()) return;

        String newName = JOptionPane.showInputDialog(this, "أدخل اسم الطالب الجديد:");
        String newEmail = JOptionPane.showInputDialog(this, "أدخل البريد الإلكتروني الجديد:");

        if (facade.cloneStudent(template, newId.trim(), newName, newEmail)) {
            log("Prototype: تم استنساخ الطالب " + newId);
            refreshAllData();
        } else {
            JOptionPane.showMessageDialog(this, "فشل الاستنساخ.");
        }
    }

    private void handleChangeState(String action) {
        String id = getSelectedStudentId();
        if (id == null) return;

        try {
            switch (action) {
                case "ACTIVE" -> facade.activateStudent(id);
                case "SUSPENDED" -> facade.suspendStudent(id);
                case "CLOSED" -> facade.closeStudent(id);
            }
            log("State + Observer: تم تغيير حالة الحساب [" + id + "] إلى " + action);
            refreshAllData();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, "انتقال غير مسموح: " + ex.getMessage(), "قواعد دورة الحياة", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleAddDynamicService() {
        String id = getSelectedStudentId();
        if (id == null) return;

        String serviceName = JOptionPane.showInputDialog(this, "اكتب اسم الخدمة الجامعية لإضافتها (مثل: مكتبة، مطعم، نقل):");
        if (serviceName != null && !serviceName.trim().isEmpty()) {
            String updatedDesc = facade.addServicesToStudent(id, serviceName.trim());
            log("Decorator: " + updatedDesc);
            refreshAllData();
        }
    }

    private void handleAddSubUnit() {
        DefaultMutableTreeNode selected = (DefaultMutableTreeNode) hierarchyTree.getLastSelectedPathComponent();
        if (selected == null || !(selected.getUserObject() instanceof AcademicUnit parentUnit)) {
            JOptionPane.showMessageDialog(this, "اختر وحدة إدارية من الشجرة أولاً.");
            return;
        }
        String type = JOptionPane.showInputDialog(this, "نوع الوحدة (كلية / قسم / فوج):", "فوج");
        String name = JOptionPane.showInputDialog(this, "اسم الوحدة الجديدة:");
        if (name != null && !name.trim().isEmpty()) {
            AcademicUnit newUnit = new AcademicUnit(type, name.trim());
            parentUnit.Add(newUnit);
            treeModel.insertNodeInto(new DefaultMutableTreeNode(newUnit), selected, selected.getChildCount());
            log("Composite: تمت إضافة [" + name + "] تحت [" + parentUnit.getName() + "]");
        }
    }

    private void handleAssignStudentToTree() {
        DefaultMutableTreeNode selected = (DefaultMutableTreeNode) hierarchyTree.getLastSelectedPathComponent();
        if (selected == null || !(selected.getUserObject() instanceof AcademicUnit targetUnit)) {
            JOptionPane.showMessageDialog(this, "اختر الفوج أو القسم في الشجرة أولاً.");
            return;
        }
        String studentId = JOptionPane.showInputDialog(this, "أدخل رقم تسجيل الطالب (ID) لإلحاقه بـ " + targetUnit.getName() + ":");
        if (studentId != null && !studentId.trim().isEmpty()) {
            StudentAccount acc = facade.getStudent(studentId.trim());
            if (acc != null) {
                targetUnit.Add(acc);
                treeModel.insertNodeInto(new DefaultMutableTreeNode(acc), selected, selected.getChildCount());
                lblUnitCount.setText("المحدد: " + targetUnit.getName() + " | إجمالي الحسابات: " + targetUnit.getAccountCount());
                log("Composite: أُلحق الطالب " + acc.getfullName() + " بـ " + targetUnit.getName());
            } else {
                JOptionPane.showMessageDialog(this, "الطالب غير موجود!");
            }
        }
    }

    // ==================== دوال مساعدة ====================
    private void refreshAllData() {
        tableModel.setRowCount(0);
        Collection<StudentAccount> list = facade.getAllStudents();

        int active = 0, pending = 0, suspended = 0;
        for (StudentAccount acc : list) {
            String status = acc.getStatu();
            if ("ACTIVE".equals(status)) active++;
            else if ("PENDING".equals(status)) pending++;
            else if ("SUSPENDED".equals(status)) suspended++;

            // تعبئة الأعمدة الثلاثة فقط: ID، الاسم، المستوى
            tableModel.addRow(new Object[]{
                    acc.getid(),
                    acc.getfullName(),
                    acc.getlevel()
            });
        }

        lblTotal.setText("الإجمالي: " + list.size());
        lblActive.setText("مفعّل: " + active);
        lblPending.setText("قيد الانتظار: " + pending);
        lblSuspended.setText("معلّق: " + suspended);
    }

    private String getSelectedStudentId() {
        int row = accountsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "يرجى تحديد طالب من الجدول أولاً.", "تنبيه", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return tableModel.getValueAt(row, 0).toString();
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        spnCourseCount.setValue(0); // يعيد خانات المواد إلى 0 تلقائياً
    }

    private void log(String message) {
        txtActivityLog.append("> " + message + "\n");
        txtActivityLog.setCaretPosition(txtActivityLog.getDocument().getLength());
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }
}