public class Student {
    private final String studentID;
    private final String name;
    private final Schedule schedule;

    public Student(String studentID, String name) {
        if (studentID == null || studentID.isBlank()) {
            throw new IllegalArgumentException("學號不得為空");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("姓名不得為空");
        }

        this.studentID = studentID;
        this.name = name;
        this.schedule = new Schedule();
    }

    public String getStudentID() {
        return studentID;
    }

    public String getName() {
        return name;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void addCourse(Course course) {
        schedule.addCourse(course);
    }

    public void removeCourse(String courseID) {
        schedule.removeCourse(courseID);
    }

    public int getTotalCredits() {
        int totalCredits = 0;
        for (Course course : schedule.getCourses()) {
            totalCredits += course.getCredit();
        }
        return totalCredits;
    }
}