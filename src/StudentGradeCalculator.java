import java.util.List;

public class StudentGradeCalculator {

    // =====================================================
    // Java 17 Feature #1: RECORDS
    // Immutable data carriers — no boilerplate needed
    // =====================================================
    record Grade(String subject, int marks) {
        public Grade {
            if (marks < 0 || marks > 100)
                throw new IllegalArgumentException("Marks must be 0-100. Got: " + marks);
        }
    }

    record Student(String id, String name, List<Grade> grades) {
        public Student { grades = List.copyOf(grades); }
        public double average() {
            return grades.stream().mapToInt(Grade::marks).average().orElse(0.0);
        }
    }

    // =====================================================
    // Java 17 Feature #2: SEALED CLASSES + RECORDS combined
    // Restricts which classes may implement GradeResult
    // =====================================================
    sealed interface GradeResult permits
        GradeResult.Outstanding, GradeResult.FirstClass,
        GradeResult.SecondClass, GradeResult.Pass, GradeResult.Fail {

        Student student(); double average(); String letterGrade(); String remarks();

        record Outstanding(Student student, double average) implements GradeResult {
            public String letterGrade() { return "A+"; }
            public String remarks()     { return "Exceptional performance!"; }
        }
        record FirstClass(Student student, double average) implements GradeResult {
            public String letterGrade() { return "A";  }
            public String remarks()     { return "Excellent work! Keep it up."; }
        }
        record SecondClass(Student student, double average) implements GradeResult {
            public String letterGrade() { return "B";  }
            public String remarks()     { return "Good performance. Room to grow."; }
        }
        record Pass(Student student, double average) implements GradeResult {
            public String letterGrade() { return "C";  }
            public String remarks()     { return "Passed. Focus on weak subjects."; }
        }
        record Fail(Student student, double average) implements GradeResult {
            public String letterGrade() { return "F";  }
            public String remarks()     { return "Did not pass. Needs improvement."; }
        }
    }

    // =====================================================
    // Grade evaluation service
    // =====================================================
    static GradeResult evaluate(Student s) {
        double avg = s.average();
        if (avg >= 90) return new GradeResult.Outstanding(s, avg);
        if (avg >= 75) return new GradeResult.FirstClass(s, avg);
        if (avg >= 60) return new GradeResult.SecondClass(s, avg);
        if (avg >= 50) return new GradeResult.Pass(s, avg);
        return          new GradeResult.Fail(s, avg);
    }

    // =====================================================
    // Java 17 Feature #3: PATTERN MATCHING with instanceof
    // No manual casting required
    // =====================================================
    static String categoryLabel(GradeResult r) {
        if (r instanceof GradeResult.Outstanding o) return "[OUTSTANDING] " + o.student().name();
        if (r instanceof GradeResult.FirstClass  f) return "[FIRST CLASS] " + f.student().name();
        if (r instanceof GradeResult.SecondClass s) return "[SECOND CLASS] " + s.student().name();
        if (r instanceof GradeResult.Pass        p) return "[PASS]         " + p.student().name();
        if (r instanceof GradeResult.Fail        f) return "[FAIL]         " + f.student().name();
        return "UNKNOWN";
    }

    static String bar(int marks) {
        return "#".repeat(marks / 10) + "-".repeat(10 - marks / 10);
    }

    // =====================================================
    // Java 17 Feature #4: TEXT BLOCKS for report output
    // Multi-line strings without escape sequences
    // =====================================================
    static void printReport(GradeResult result) {
        var s  = result.student();
        var sb = new StringBuilder();
        for (Grade g : s.grades()) {
            sb.append(String.format("  %-18s : %3d/100  [%s]%n",
                g.subject(), g.marks(), bar(g.marks())));
        }

        String report = """
                +--------------------------------------------------+
                |           STUDENT REPORT CARD                    |
                +--------------------------------------------------+
                  ID      : %s
                  Name    : %s
                +--------------------------------------------------+
                  SUBJECT SCORES
                %s
                +--------------------------------------------------+
                  Average : %.2f / 100
                  Grade   : %s
                  Status  : %s
                  Remarks : %s
                +--------------------------------------------------+
                """.formatted(
                    s.id(), s.name(),
                    sb.toString().stripTrailing(),
                    result.average(), result.letterGrade(),
                    statusBadge(result), result.remarks()
        );
        System.out.println(report);
    }

    static String statusBadge(GradeResult r) {
        if (r instanceof GradeResult.Outstanding) return "*** OUTSTANDING ***";
        if (r instanceof GradeResult.FirstClass)  return "**  FIRST CLASS  **";
        if (r instanceof GradeResult.SecondClass) return "*   SECOND CLASS  *";
        if (r instanceof GradeResult.Pass)        return "    PASS           ";
        if (r instanceof GradeResult.Fail)        return "!!! FAIL        !!!";
        return "UNKNOWN";
    }

    static void printClassSummary(List<Student> students) {
        long outstanding = students.stream().map(StudentGradeCalculator::evaluate).filter(r -> r instanceof GradeResult.Outstanding).count();
        long firstClass  = students.stream().map(StudentGradeCalculator::evaluate).filter(r -> r instanceof GradeResult.FirstClass).count();
        long secondClass = students.stream().map(StudentGradeCalculator::evaluate).filter(r -> r instanceof GradeResult.SecondClass).count();
        long pass        = students.stream().map(StudentGradeCalculator::evaluate).filter(r -> r instanceof GradeResult.Pass).count();
        long fail        = students.stream().map(StudentGradeCalculator::evaluate).filter(r -> r instanceof GradeResult.Fail).count();
        double avg       = students.stream().mapToDouble(Student::average).average().orElse(0.0);

        // Text Block for class summary
        String summary = """
                +--------------------------------------------------+
                |                 CLASS SUMMARY                    |
                +--------------------------------------------------+
                  Total Students  : %d
                  Class Average   : %.2f / 100
                +--------------------------------------------------+
                  OUTSTANDING     : %d student(s)
                  FIRST CLASS     : %d student(s)
                  SECOND CLASS    : %d student(s)
                  PASS            : %d student(s)
                  FAIL            : %d student(s)
                +--------------------------------------------------+
                """.formatted(students.size(), avg,
                    outstanding, firstClass, secondClass, pass, fail);
        System.out.println(summary);

        // Pattern matching used to print per-student status line
        System.out.println("  STUDENT STATUS (via Pattern Matching):");
        for (var s : students) {
            System.out.println("  " + categoryLabel(evaluate(s)));
        }
        System.out.println();
    }

    // =====================================================
    // Entry point
    // =====================================================
    public static void main(String[] args) {
        var students = List.of(
            new Student("S001", "Aanya Sharma",  List.of(
                new Grade("Mathematics",  88), new Grade("Physics", 76),
                new Grade("Chemistry",    91), new Grade("English", 83),
                new Grade("Computer Sci", 95))),
            new Student("S002", "Rohan Mehta",   List.of(
                new Grade("Mathematics",  55), new Grade("Physics", 48),
                new Grade("Chemistry",    60), new Grade("English", 52),
                new Grade("Computer Sci", 58))),
            new Student("S003", "Priya Nair",    List.of(
                new Grade("Mathematics",  72), new Grade("Physics", 69),
                new Grade("Chemistry",    74), new Grade("English", 88),
                new Grade("Computer Sci", 79))),
            new Student("S004", "Kiran Desai",   List.of(
                new Grade("Mathematics",  38), new Grade("Physics", 42),
                new Grade("Chemistry",    35), new Grade("English", 40),
                new Grade("Computer Sci", 45))),
            new Student("S005", "Neha Iyer",     List.of(
                new Grade("Mathematics",  97), new Grade("Physics", 94),
                new Grade("Chemistry",    99), new Grade("English", 96),
                new Grade("Computer Sci", 98)))
        );

        for (var student : students) {
            printReport(evaluate(student));
        }
        printClassSummary(students);
    }
}
