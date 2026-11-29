import java.awt.*;
import java.awt.event.*;
import java.util.*;

/**
 * Student Management System (Java Mini Project - B.E. CSE AI & ML, APEC)
 * Team: Karthika. S (420425148006), Rubini. D (420425148016),
 *       Sathiyapriya. S (420425148019), Nisha. B (420425148010)
 */
class Student {
    String regNo;
    String name;
    String dept;
    double cgpa;
    int attendance;

    Student(String regNo, String name, String dept, double cgpa, int attendance) {
        this.regNo = regNo;
        this.name = name;
        this.dept = dept;
        this.cgpa = cgpa;
        this.attendance = attendance;
    }

    String getGrade() {
        if (cgpa >= 9.0) return "O (Outstanding)";
        if (cgpa >= 8.0) return "A+ (Excellent)";
        if (cgpa >= 7.0) return "A (Very Good)";
        if (cgpa >= 6.0) return "B+ (Good)";
        return "B (Pass)";
    }

    @Override
    public String toString() {
        return String.format("%-14s | %-18s | %-10s | CGPA: %.2f (%s) | Att: %d%%",
                regNo, name, dept, cgpa, getGrade(), attendance);
    }
}

public class StudentManagementSystem extends Frame implements ActionListener {
    private final ArrayList<Student> students = new ArrayList<>();
    private final TextField tfReg, tfName, tfDept, tfCgpa, tfAtt, tfSearch;
    private final TextArea displayArea;
    private final Button btnAdd, btnView, btnSearch, btnDelete, btnClear;

    public StudentManagementSystem() {
        // Preloaded APEC CSE (AI & ML) Team Data
        students.add(new Student("420425148006", "Karthika. S", "CSE (AIML)", 8.95, 94));
        students.add(new Student("420425148016", "Rubini. D", "CSE (AIML)", 8.89, 96));
        students.add(new Student("420425148019", "Sathiyapriya. S", "CSE (AIML)", 8.82, 92));
        students.add(new Student("420425148010", "Nisha. B", "CSE (AIML)", 8.76, 91));

        setTitle("APEC Student Management System — Java Mini Project");
        setSize(760, 560);
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(241, 245, 249));

        Label header = new Label("ADHIPARASAKTHI ENGINEERING COLLEGE — STUDENT MANAGEMENT SYSTEM", Label.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);
        add(header, BorderLayout.NORTH);

        Panel formPanel = new Panel(new GridLayout(6, 2, 8, 8));
        formPanel.add(new Label("  Register Number (12-digit):"));
        tfReg = new TextField();
        formPanel.add(tfReg);

        formPanel.add(new Label("  Student Name:"));
        tfName = new TextField();
        formPanel.add(tfName);

        formPanel.add(new Label("  Department:"));
        tfDept = new TextField("CSE (AIML)");
        formPanel.add(tfDept);

        formPanel.add(new Label("  CGPA (0.0 - 10.0):"));
        tfCgpa = new TextField();
        formPanel.add(tfCgpa);

        formPanel.add(new Label("  Attendance (%):"));
        tfAtt = new TextField("90");
        formPanel.add(tfAtt);

        formPanel.add(new Label("  Search / Delete Reg No:"));
        tfSearch = new TextField();
        formPanel.add(tfSearch);

        Panel btnPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnAdd = new Button("Add Student");
        btnView = new Button("View All Records");
        btnSearch = new Button("Search by Reg No");
        btnDelete = new Button("Delete Record");
        btnClear = new Button("Clear Fields");

        for (Button b : new Button[]{btnAdd, btnView, btnSearch, btnDelete, btnClear}) {
            b.addActionListener(this);
            btnPanel.add(b);
        }

        Panel centerWrap = new Panel(new BorderLayout());
        centerWrap.add(formPanel, BorderLayout.NORTH);
        centerWrap.add(btnPanel, BorderLayout.CENTER);

        displayArea = new TextArea(14, 80);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setEditable(false);
        centerWrap.add(displayArea, BorderLayout.SOUTH);

        add(centerWrap, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        refreshList();
        setVisible(true);
    }

    private void refreshList() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REGISTERED STUDENT RECORDS (TOTAL: ").append(students.size()).append(") ===\n");
        for (Student s : students) {
            sb.append(s.toString()).append("\n");
        }
        displayArea.setText(sb.toString());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            try {
                String reg = tfReg.getText().trim();
                String name = tfName.getText().trim();
                String dept = tfDept.getText().trim();
                double cgpa = Double.parseDouble(tfCgpa.getText().trim());
                int att = Integer.parseInt(tfAtt.getText().trim());
                if (reg.isEmpty() || name.isEmpty() || cgpa < 0 || cgpa > 10 || att < 0 || att > 100) {
                    displayArea.setText("[ERROR] Enter valid Reg No, Name, CGPA (0-10), and Attendance (0-100).");
                    return;
                }
                for (Student s : students) {
                    if (s.regNo.equals(reg)) {
                        displayArea.setText("[ERROR] Register Number " + reg + " already exists!");
                        return;
                    }
                }
                students.add(new Student(reg, name, dept, cgpa, att));
                refreshList();
            } catch (NumberFormatException ex) {
                displayArea.setText("[ERROR] CGPA and Attendance must be valid numbers.");
            }
        } else if (e.getSource() == btnView) {
            refreshList();
        } else if (e.getSource() == btnSearch) {
            String q = tfSearch.getText().trim();
            for (Student s : students) {
                if (s.regNo.equalsIgnoreCase(q)) {
                    displayArea.setText("[FOUND]\n" + s.toString());
                    return;
                }
            }
            displayArea.setText("[NOT FOUND] No student with Register Number: " + q);
        } else if (e.getSource() == btnDelete) {
            String q = tfSearch.getText().trim();
            boolean removed = students.removeIf(s -> s.regNo.equalsIgnoreCase(q));
            if (removed) {
                refreshList();
            } else {
                displayArea.setText("[NOT FOUND] Cannot delete; Register Number not found: " + q);
            }
        } else if (e.getSource() == btnClear) {
            tfReg.setText("");
            tfName.setText("");
            tfCgpa.setText("");
            tfSearch.setText("");
        }
    }

    public static void main(String[] args) {
        new StudentManagementSystem();
    }
}
