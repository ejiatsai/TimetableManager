import java.util.Objects;

public class Course {
    private String name;
    private String teacher;
    private String classroom;
    private int credit;
    private final TimeSlot timeSlot;
    private String courseID;
    private final CourseTypes courseTypes;

    public Course(String courseID,String name,String teacher,String classroom,int credit,int dayOfWeek,int startPeriod,int endPeriod,CourseTypes courseTypes){
        if(credit < 0){
            throw new IllegalArgumentException("學分不能為負數");
        }
        this.courseID = courseID;
        this.name = name;
        this.teacher = teacher;
        this.classroom = classroom;
        this.credit = credit;
        this.timeSlot = new TimeSlot(dayOfWeek, startPeriod, endPeriod);
        this.courseTypes = Objects.requireNonNull(courseTypes, "課程類型不得為空");
    }

    public String getName(){
        return name;
    }

    public String getTeacher(){
        return teacher;
    }

    public String getClassroom(){
        return classroom;
    }

    public int getCredit(){
        return credit;
    }

    public int getStartPeriod(){
        return timeSlot.getStartPeriod();
    }

    public int getEndPeriod(){
        return timeSlot.getEndPeriod();
    }

    public String getCourseID(){
        return courseID;
    }

    public int getDayOfWeek(){
        return timeSlot.getDayOfWeek();
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public CourseTypes getCourseType() {
        return courseTypes;
    }

    public String getCourseTypeLabel() {
        return courseTypes.getLabel();
    }
}
