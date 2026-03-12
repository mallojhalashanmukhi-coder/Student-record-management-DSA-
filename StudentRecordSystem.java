import java.util.*;
import java.time.*;
import java.time.format.*;

public class StudentRecordSystem {

    // ══════════════════════════════════════════════════════════════
    // DATA MODELS
    // ══════════════════════════════════════════════════════════════

    static class Student {
        String id, name, className, email, status;
        Student(String id, String name, String className, String email) {
            this.id = id; this.name = name; this.className = className;
            this.email = email; this.status = "Active";
        }
        String initials() {
            String[] p = name.trim().split("\\s+");
            String s = "";
            for (String w : p) { if (!w.isEmpty()) s += w.charAt(0); if (s.length() == 2) break; }
            return s.toUpperCase();
        }
    }

    static class Subject {
        String name, code, teacher;
        Subject(String name, String code, String teacher) {
            this.name = name; this.code = code; this.teacher = teacher;
        }
    }

    static class Grade {
        String studentId, subject, remarks;
        int marks;
        Grade(String studentId, String subject, int marks, String remarks) {
            this.studentId = studentId; this.subject = subject;
            this.marks = marks; this.remarks = remarks;
        }
        String letterGrade() {
            if (marks >= 95) return "A+"; if (marks >= 85) return "A";
            if (marks >= 80) return "B+"; if (marks >= 75) return "B";
            if (marks >= 70) return "C+"; if (marks >= 60) return "C";
            if (marks >= 50) return "D";  return "F";
        }
    }

    static class Attendance {
        String studentId, status, remarks;
        LocalDate date;
        Attendance(String studentId, LocalDate date, String status, String remarks) {
            this.studentId = studentId; this.date = date;
            this.status = status; this.remarks = remarks;
        }
    }

    static class Notification {
        static int counter = 1;
        int id; String icon, message, time; boolean unread;
        Notification(String icon, String message) {
            this.id = counter++; this.icon = icon; this.message = message;
            this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM HH:mm"));
            this.unread = true;
        }
    }

    static class Feedback {
        String name, category, message, date;
        Feedback(String name, String category, String message) {
            this.name = name.isBlank() ? "Anonymous" : name.trim();
            this.category = category; this.message = message;
            this.date = LocalDate.now().toString();
        }
    }

    // ══════════════════════════════════════════════════════════════
    // IN-MEMORY DATA STORES
    // ══════════════════════════════════════════════════════════════

    static List<Student>      students      = new ArrayList<>();
    static List<Subject>      subjects      = new ArrayList<>();
    static List<Grade>        grades        = new ArrayList<>();
    static List<Attendance>   attendance    = new ArrayList<>();
    static List<Notification> notifications = new ArrayList<>();
    static List<Feedback>     feedbacks     = new ArrayList<>();

    static Map<String, String> users = new HashMap<>();
    static String currentUser = null;

    static Scanner sc = new Scanner(System.in);

    // ══════════════════════════════════════════════════════════════
    // SEED DATA
    // ══════════════════════════════════════════════════════════════

    static void seedData() {
        students.add(new Student("101", "Rahul Sharma",  "10-A", "rahul@school.com"));
        students.add(new Student("102", "Sneha Verma",   "10-A", "sneha@school.com"));
        students.add(new Student("103", "Arun Kumar",    "10-B", "arun@school.com"));
        students.add(new Student("104", "Priya Mehta",   "10-B", "priya@school.com"));
        students.add(new Student("105", "Rohit Kapoor",  "10-A", "rohit@school.com"));

        subjects.add(new Subject("Mathematics", "MAT101", "Mr. Sharma"));
        subjects.add(new Subject("Science",     "SCI101", "Mrs. Patel"));
        subjects.add(new Subject("English",     "ENG101", "Ms. Gupta"));
        subjects.add(new Subject("History",     "HIS101", "Mr. Nair"));
        subjects.add(new Subject("Computer",    "COM101", "Mr. Rao"));

        grades.add(new Grade("101", "Mathematics", 85, "Excellent"));
        grades.add(new Grade("101", "Science",     78, "Good"));
        grades.add(new Grade("102", "Mathematics", 72, "Good"));
        grades.add(new Grade("102", "Science",     88, "Excellent"));
        grades.add(new Grade("103", "Mathematics", 92, "Outstanding"));
        grades.add(new Grade("103", "English",     80, "Very Good"));
        grades.add(new Grade("104", "Mathematics", 65, "Satisfactory"));
        grades.add(new Grade("104", "History",     71, "Good"));
        grades.add(new Grade("105", "Computer",    95, "Outstanding"));
        grades.add(new Grade("105", "History",     70, "Good"));

        notifications.add(new Notification("📝", "Grades for Mathematics have been updated"));
        notifications.add(new Notification("👤", "New student Kavya Singh added to Class 10-A"));
        notifications.add(new Notification("📅", "Attendance not marked for 3 students today"));
        notifications.add(new Notification("⚠️",  "Rohit Kapoor has below 75% attendance"));
        notifications.add(new Notification("🏆", "Arun Kumar scored highest in Mathematics (92%)"));
        notifications.get(3).unread = false;
        notifications.get(4).unread = false;

        users.put("admin",   "admin123");
        users.put("teacher", "teacher123");
    }

    // ══════════════════════════════════════════════════════════════
    // MAIN
    // ══════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        seedData();
        clearScreen();
        banner();
        loginLoop();
    }

    // ══════════════════════════════════════════════════════════════
    // LOGIN
    // ══════════════════════════════════════════════════════════════

    static void loginLoop() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         🎓 STUDENT LOGIN             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("  (Default: admin / admin123)");
            System.out.print("\n  Username : "); String user = sc.nextLine().trim();
            System.out.print("  Password : "); String pass = sc.nextLine().trim();

            if (users.containsKey(user) && users.get(user).equals(pass)) {
                currentUser = user;
                toast("✅ Welcome, " + currentUser + "!");
                mainMenu();
            } else {
                System.out.println("\n  ⚠️  Invalid credentials. Please try again.");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // MAIN MENU
    // ══════════════════════════════════════════════════════════════

    static void mainMenu() {
        while (currentUser != null) {
            clearScreen();
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.printf ("║  📊 DASHBOARD  [User: %-14s]║%n", currentUser);
            System.out.println("╠══════════════════════════════════════╣");
            System.out.printf ("║  Students   : %-4d  Subjects : %-4d  ║%n", students.size(), subjects.size());
            System.out.printf ("║  Grades     : %-4d  Avg Mark : %-4.0f%%  ║%n", grades.size(), overallAvg());
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. 👨‍🎓 Students                      ║");
            System.out.println("║  2. 📚 Subjects                       ║");
            System.out.println("║  3. 📅 Attendance                     ║");
            System.out.println("║  4. 📝 Grades                         ║");
            System.out.println("║  5. 📋 Reports                        ║");
            System.out.println("║  6. 🔔 Notifications  [" + unreadCount() + " unread]       ║");
            System.out.println("║  7. 💬 Feedback                       ║");
            System.out.println("║  0. 🚪 Logout                         ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("  Choose: ");

            switch (sc.nextLine().trim()) {
                case "1" -> studentsMenu();
                case "2" -> subjectsMenu();
                case "3" -> attendanceMenu();
                case "4" -> gradesMenu();
                case "5" -> reportsMenu();
                case "6" -> notificationsMenu();
                case "7" -> feedbackMenu();
                case "0" -> { currentUser = null; toast("👋 Logged out. Goodbye!"); return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // STUDENTS
    // ══════════════════════════════════════════════════════════════

    static void studentsMenu() {
        while (true) {
            clearScreen();
            header("👨‍🎓 STUDENTS");
            System.out.println("  1. List all students");
            System.out.println("  2. Search student");
            System.out.println("  3. Add student");
            System.out.println("  4. Delete student");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> { listStudents(students); pause(); }
                case "2" -> {
                    System.out.print("  Search (name or ID): ");
                    String q = sc.nextLine().toLowerCase();
                    List<Student> res = new ArrayList<>();
                    for (Student s : students)
                        if (s.name.toLowerCase().contains(q) || s.id.contains(q)) res.add(s);
                    listStudents(res); pause();
                }
                case "3" -> addStudent();
                case "4" -> deleteStudent();
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void listStudents(List<Student> list) {
        System.out.println();
        if (list.isEmpty()) { System.out.println("  No students found."); return; }
        System.out.println("  ┌────┬──────────────────────┬────────┬────────┬────────────────────────────┬─────────┐");
        System.out.println("  │ #  │ Name                 │ ID     │ Class  │ Email                      │ Status  │");
        System.out.println("  ├────┼──────────────────────┼────────┼────────┼────────────────────────────┼─────────┤");
        int i = 1;
        for (Student s : list) {
            System.out.printf("  │ %-2d │ %-20s │ %-6s │ %-6s │ %-26s │ %-7s │%n",
                    i++, s.name, s.id, s.className, s.email, s.status);
        }
        System.out.println("  └────┴──────────────────────┴────────┴────────┴────────────────────────────┴─────────┘");
    }

    static void addStudent() {
        clearScreen(); header("➕ ADD STUDENT");
        System.out.print("  Full Name   : "); String name  = sc.nextLine().trim();
        System.out.print("  Student ID  : "); String id    = sc.nextLine().trim();
        System.out.print("  Class       : "); String cls   = sc.nextLine().trim();
        System.out.print("  Email       : "); String email = sc.nextLine().trim();
        for (Student s : students) {
            if (s.id.equals(id)) { toast("⚠️  Student ID already exists!"); pause(); return; }
        }
        students.add(new Student(id, name, cls, email));
        pushNotif("👤", "New student " + name + " added to Class " + cls);
        toast("✅ Student added successfully!"); pause();
    }

    static void deleteStudent() {
        System.out.print("  Enter Student ID to delete: ");
        String id = sc.nextLine().trim();
        boolean removed = students.removeIf(s -> s.id.equals(id));
        toast(removed ? "✅ Student removed." : "⚠️  Student not found."); pause();
    }

    // ══════════════════════════════════════════════════════════════
    // SUBJECTS
    // ══════════════════════════════════════════════════════════════

    static void subjectsMenu() {
        while (true) {
            clearScreen();
            header("📚 SUBJECTS & RESULTS");
            System.out.println("  1. List all subjects");
            System.out.println("  2. Add subject");
            System.out.println("  3. Remove subject");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> { listSubjects(); pause(); }
                case "2" -> addSubject();
                case "3" -> removeSubject();
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void listSubjects() {
        System.out.println();
        System.out.println("  ┌──────────────────────┬──────────┬─────────────────────┐");
        System.out.println("  │ Subject              │ Code     │ Teacher             │");
        System.out.println("  ├──────────────────────┼──────────┼─────────────────────┤");
        for (Subject s : subjects)
            System.out.printf("  │ %-20s │ %-8s │ %-19s │%n", s.name, s.code, s.teacher);
        System.out.println("  └──────────────────────┴──────────┴─────────────────────┘");
    }

    static void addSubject() {
        clearScreen(); header("➕ ADD SUBJECT");
        System.out.print("  Subject Name : "); String name    = sc.nextLine().trim();
        System.out.print("  Code         : "); String code    = sc.nextLine().trim();
        System.out.print("  Teacher      : "); String teacher = sc.nextLine().trim();
        for (Subject s : subjects) {
            if (s.code.equalsIgnoreCase(code)) { toast("⚠️  Subject code already exists!"); pause(); return; }
        }
        subjects.add(new Subject(name, code, teacher));
        toast("✅ Subject added!"); pause();
    }

    static void removeSubject() {
        System.out.print("  Enter Subject Code to remove: ");
        String code = sc.nextLine().trim();
        boolean removed = subjects.removeIf(s -> s.code.equalsIgnoreCase(code));
        toast(removed ? "✅ Subject removed." : "⚠️  Subject not found."); pause();
    }

    // ══════════════════════════════════════════════════════════════
    // ATTENDANCE
    // ══════════════════════════════════════════════════════════════

    static void attendanceMenu() {
        while (true) {
            clearScreen();
            header("📅 ATTENDANCE");
            System.out.println("  1. Mark attendance for today");
            System.out.println("  2. Mark attendance for specific date");
            System.out.println("  3. View attendance by date");
            System.out.println("  4. View student attendance summary");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> markAttendance(LocalDate.now());
                case "2" -> {
                    System.out.print("  Date (YYYY-MM-DD): ");
                    try { markAttendance(LocalDate.parse(sc.nextLine().trim())); }
                    catch (Exception e) { toast("⚠️  Invalid date format."); pause(); }
                }
                case "3" -> {
                    System.out.print("  Date (YYYY-MM-DD): ");
                    try { viewAttByDate(LocalDate.parse(sc.nextLine().trim())); pause(); }
                    catch (Exception e) { toast("⚠️  Invalid date format."); pause(); }
                }
                case "4" -> { attSummary(); pause(); }
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void markAttendance(LocalDate date) {
        clearScreen(); header("📅 MARK ATTENDANCE — " + date);
        if (students.isEmpty()) { toast("⚠️  No students found."); pause(); return; }
        for (Student s : students) {
            System.out.printf("  %s (%s) — [P]resent / [A]bsent / [L]ate > ", s.name, s.id);
            String input = sc.nextLine().trim().toUpperCase();
            String status = input.equals("A") ? "Absent" : input.equals("L") ? "Late" : "Present";
            System.out.print("  Remarks (Enter to skip): ");
            String remarks = sc.nextLine().trim();
            attendance.removeIf(a -> a.studentId.equals(s.id) && a.date.equals(date));
            attendance.add(new Attendance(s.id, date, status, remarks));
        }
        pushNotif("📅", "Attendance saved for " + date);
        toast("✅ Attendance saved for " + date + "!"); pause();
    }

    static void viewAttByDate(LocalDate date) {
        System.out.println();
        List<Attendance> list = new ArrayList<>();
        for (Attendance a : attendance) if (a.date.equals(date)) list.add(a);
        if (list.isEmpty()) { System.out.println("  No attendance records for " + date); return; }
        System.out.println("  ┌──────────────────────┬──────────┬──────────────────────────────┐");
        System.out.println("  │ Student              │ Status   │ Remarks                      │");
        System.out.println("  ├──────────────────────┼──────────┼──────────────────────────────┤");
        for (Attendance a : list) {
            Student s = findStudent(a.studentId);
            String name = s != null ? s.name : a.studentId;
            System.out.printf("  │ %-20s │ %-8s │ %-28s │%n", name, a.status, a.remarks);
        }
        System.out.println("  └──────────────────────┴──────────┴──────────────────────────────┘");
    }

    static void attSummary() {
        clearScreen(); header("📅 ATTENDANCE SUMMARY");
        System.out.println();
        System.out.println("  ┌──────────────────────┬────────────────────────┐");
        System.out.println("  │ Student              │ Attendance %           │");
        System.out.println("  ├──────────────────────┼────────────────────────┤");
        for (Student s : students) {
            double pct = attPct(s.id);
            String bar = "█".repeat((int)(pct / 10)) + "░".repeat(10 - (int)(pct / 10));
            System.out.printf("  │ %-20s │ %s %.0f%%  │%n", s.name, bar, pct);
        }
        System.out.println("  └──────────────────────┴────────────────────────┘");
        if (attendance.isEmpty())
            System.out.println("  (No attendance records yet. Mark attendance first.)");
    }

    // ══════════════════════════════════════════════════════════════
    // GRADES
    // ══════════════════════════════════════════════════════════════

    static void gradesMenu() {
        while (true) {
            clearScreen();
            header("📝 GRADES");
            System.out.println("  1. View all grades");
            System.out.println("  2. Filter by subject");
            System.out.println("  3. View grades for a student");
            System.out.println("  4. Enter / update grade");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> { listGrades(grades); pause(); }
                case "2" -> {
                    System.out.print("  Subject name: ");
                    String sub = sc.nextLine().trim();
                    List<Grade> filtered = new ArrayList<>();
                    for (Grade g : grades) if (g.subject.equalsIgnoreCase(sub)) filtered.add(g);
                    listGrades(filtered); pause();
                }
                case "3" -> {
                    System.out.print("  Student ID: ");
                    String sid = sc.nextLine().trim();
                    List<Grade> sg = new ArrayList<>();
                    for (Grade g : grades) if (g.studentId.equals(sid)) sg.add(g);
                    listGrades(sg); pause();
                }
                case "4" -> enterGrade();
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void listGrades(List<Grade> list) {
        System.out.println();
        if (list.isEmpty()) { System.out.println("  No grade records found."); return; }
        System.out.println("  ┌────────┬──────────────────┬───────┬───────┬────────────────────┐");
        System.out.println("  │ Stu.ID │ Subject          │ Marks │ Grade │ Remarks            │");
        System.out.println("  ├────────┼──────────────────┼───────┼───────┼────────────────────┤");
        for (Grade g : list)
            System.out.printf("  │ %-6s │ %-16s │ %-5d │ %-5s │ %-18s │%n",
                    g.studentId, g.subject, g.marks, g.letterGrade(), g.remarks);
        System.out.println("  └────────┴──────────────────┴───────┴───────┴────────────────────┘");
    }

    static void enterGrade() {
        clearScreen(); header("✏️  ENTER / UPDATE GRADE");
        System.out.print("  Student ID : "); String sid     = sc.nextLine().trim();
        System.out.print("  Subject    : "); String subject = sc.nextLine().trim();
        System.out.print("  Marks /100 : ");
        int marks;
        try { marks = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { toast("⚠️  Invalid marks."); pause(); return; }
        System.out.print("  Remarks    : "); String remarks = sc.nextLine().trim();
        grades.removeIf(g -> g.studentId.equals(sid) && g.subject.equalsIgnoreCase(subject));
        grades.add(new Grade(sid, subject, marks, remarks));
        pushNotif("📝", "Grade updated for Student " + sid + " in " + subject);
        toast("✅ Grade saved!"); pause();
    }

    // ══════════════════════════════════════════════════════════════
    // REPORTS
    // ══════════════════════════════════════════════════════════════

    static void reportsMenu() {
        while (true) {
            clearScreen();
            header("📋 REPORTS");
            System.out.println("  1. Full report");
            System.out.println("  2. Subject-wise performance");
            System.out.println("  3. Student grade summaries");
            System.out.println("  4. Attendance overview");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> { fullReport(); pause(); }
                case "2" -> { subjectPerformance(); pause(); }
                case "3" -> { gradeSummaries(); pause(); }
                case "4" -> { attSummary(); pause(); }
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void fullReport() {
        clearScreen();
        System.out.println("\n  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║           📋 FULL STUDENT RECORD REPORT                 ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.printf ("  Total Students   : %d%n", students.size());
        System.out.printf ("  Total Subjects   : %d%n", subjects.size());
        System.out.printf ("  Grade Entries    : %d%n", grades.size());
        System.out.printf ("  Overall Avg Marks: %.1f%%%n", overallAvg());
        System.out.printf ("  Class Avg Grade  : %s%n", avgLetterGrade());
        System.out.println();
        subjectPerformance();
        System.out.println();
        gradeSummaries();
    }

    static void subjectPerformance() {
        System.out.println("\n  📊 SUBJECT-WISE PERFORMANCE");
        System.out.println("  ┌──────────────────────┬───────────┬────────────────────────────┐");
        System.out.println("  │ Subject              │ Avg Marks │ Bar                        │");
        System.out.println("  ├──────────────────────┼───────────┼────────────────────────────┤");
        Map<String, List<Integer>> map = new LinkedHashMap<>();
        for (Grade g : grades) map.computeIfAbsent(g.subject, k -> new ArrayList<>()).add(g.marks);
        for (Map.Entry<String, List<Integer>> e : map.entrySet()) {
            double avg = e.getValue().stream().mapToInt(i->i).average().orElse(0);
            int bars = (int)(avg / 5);
            System.out.printf("  │ %-20s │   %5.1f%%  │ %-26s │%n",
                    e.getKey(), avg, "█".repeat(bars) + "░".repeat(20 - bars));
        }
        System.out.println("  └──────────────────────┴───────────┴────────────────────────────┘");
    }

    static void gradeSummaries() {
        System.out.println("\n  🏆 STUDENT GRADE SUMMARIES");
        System.out.println("  ┌──────────────────────┬────────┬──────────┬───────┬──────────────────────┐");
        System.out.println("  │ Student              │ Graded │ Avg Marks│ Best  │ Performance          │");
        System.out.println("  ├──────────────────────┼────────┼──────────┼───────┼──────────────────────┤");
        for (Student s : students) {
            List<Grade> sg = new ArrayList<>();
            for (Grade g : grades) if (g.studentId.equals(s.id)) sg.add(g);
            double avg = sg.stream().mapToInt(g->g.marks).average().orElse(0);
            String best = sg.stream().min(Comparator.comparingInt(g -> gradeRank(g.letterGrade())))
                    .map(Grade::letterGrade).orElse("N/A");
            String perf = avg>=90?"🌟 Outstanding":avg>=80?"✅ Excellent":avg>=70?"👍 Good":avg>=60?"📘 Satisfactory":"⚠️  Needs Work";
            System.out.printf("  │ %-20s │  %-5d │  %5.1f%%  │ %-5s │ %-20s │%n",
                    s.name, sg.size(), avg, best, perf);
        }
        System.out.println("  └──────────────────────┴────────┴──────────┴───────┴──────────────────────┘");
    }

    // ══════════════════════════════════════════════════════════════
    // NOTIFICATIONS
    // ══════════════════════════════════════════════════════════════

    static void notificationsMenu() {
        while (true) {
            clearScreen();
            header("🔔 NOTIFICATIONS  [" + unreadCount() + " unread]");
            System.out.println();
            if (notifications.isEmpty()) {
                System.out.println("  🎉 You're all caught up!");
            } else {
                int i = 1;
                for (Notification n : notifications) {
                    System.out.printf("  %s %d. %s %s%n", n.unread ? "●" : "○", i++, n.icon, n.message);
                    System.out.printf("       %s  [%s]%n", n.time, n.unread ? "UNREAD" : "read");
                }
            }
            System.out.println("\n  1. Mark all as read");
            System.out.println("  2. Clear all notifications");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> { notifications.forEach(n -> n.unread = false); toast("✅ All marked as read."); }
                case "2" -> { notifications.clear(); toast("✅ All notifications cleared."); return; }
                case "0" -> { return; }
                default  -> System.out.println("  ⚠️  Invalid option.");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // FEEDBACK
    // ══════════════════════════════════════════════════════════════

    static void feedbackMenu() {
        while (true) {
            clearScreen();
            header("💬 FEEDBACK");
            System.out.println("  1. Submit feedback");
            System.out.println("  2. View feedback log");
            System.out.println("  0. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> submitFeedback();
                case "2" -> { viewFeedback(); pause(); }
                case "0" -> { return; }
                default  -> { System.out.println("  ⚠️  Invalid option."); pause(); }
            }
        }
    }

    static void submitFeedback() {
        clearScreen(); header("✍️  SUBMIT FEEDBACK");
        System.out.print("  Your Name (blank = Anonymous): "); String name = sc.nextLine();
        System.out.println("  Category: 1=General  2=Academic  3=Facility  4=Staff  5=Other");
        System.out.print("  Choose: ");
        String cat = switch (sc.nextLine().trim()) {
            case "2" -> "Academic"; case "3" -> "Facility";
            case "4" -> "Staff";    case "5" -> "Other";
            default  -> "General";
        };
        System.out.print("  Message: "); String msg = sc.nextLine().trim();
        if (msg.isEmpty()) { toast("⚠️  Message cannot be empty."); pause(); return; }
        feedbacks.add(0, new Feedback(name, cat, msg));
        toast("✅ Thank you for your feedback!"); pause();
    }

    static void viewFeedback() {
        clearScreen(); header("📋 FEEDBACK LOG");
        System.out.println();
        if (feedbacks.isEmpty()) { System.out.println("  No feedback submitted yet."); return; }
        for (Feedback f : feedbacks) {
            System.out.printf("  ┌─ %s  [%s]  %s%n", f.name, f.category, f.date);
            System.out.printf("  └─ %s%n%n", f.message);
        }
    }

    // ══════════════════════════════════════════════════════════════
    // HELPERS / UTILITIES
    // ══════════════════════════════════════════════════════════════

    static Student findStudent(String id) {
        for (Student s : students) if (s.id.equals(id)) return s;
        return null;
    }

    static double attPct(String sid) {
        long total   = attendance.stream().filter(a -> a.studentId.equals(sid)).count();
        long present = attendance.stream().filter(a -> a.studentId.equals(sid)
                && (a.status.equals("Present") || a.status.equals("Late"))).count();
        return total == 0 ? 0 : (present * 100.0) / total;
    }

    static double overallAvg() {
        return grades.stream().mapToInt(g -> g.marks).average().orElse(0);
    }

    static String avgLetterGrade() {
        double avg = overallAvg();
        if (avg >= 95) return "A+"; if (avg >= 85) return "A";
        if (avg >= 80) return "B+"; if (avg >= 75) return "B";
        if (avg >= 70) return "C+"; if (avg >= 60) return "C";
        if (avg >= 50) return "D";  return "F";
    }

    static int gradeRank(String g) {
        String[] o = {"A+","A","B+","B","C+","C","D","F"};
        for (int i = 0; i < o.length; i++) if (o[i].equals(g)) return i;
        return 99;
    }

    static long unreadCount() {
        return notifications.stream().filter(n -> n.unread).count();
    }

    static void pushNotif(String icon, String msg) {
        notifications.add(0, new Notification(icon, msg));
    }

    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void banner() {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║   🎓  Student Record Management System      ║");
        System.out.println("  ║       Java Console Application              ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    static void header(String title) {
        System.out.println("\n  ══════════════════════════════════════════════");
        System.out.println("    " + title);
        System.out.println("  ══════════════════════════════════════════════");
    }

    static void toast(String msg) {
        System.out.println("\n  " + msg);
    }

    static void pause() {
        System.out.print("\n  Press Enter to continue...");
        sc.nextLine();
    }
}