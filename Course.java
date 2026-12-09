import java.util.Objects;

public class Course {
    private String name;
    private String teacher;
    private String classroom;
    private int credit;
    private int startPeriod;
    private int endPeriod;
    private int dayOfWeek;
    private String courseID;
    private final CourseTypes courseTypes;

    public Course(String courseID,String name,String teacher,String classroom,int credit,int dayOfWeek,int startPeriod,int endPeriod,CourseTypes courseTypes){
        if(startPeriod > endPeriod){
            throw new IllegalArgumentException("課程起始時間不得大於課程結束時間");
        }
        if(credit < 0){
            throw new IllegalArgumentException("學分不能為負數");
        }
        if(dayOfWeek < 1 || dayOfWeek > 7){
            throw new IllegalArgumentException("一周為1-7");
        }
        if(startPeriod < 1 || startPeriod > 13){
            throw new IllegalArgumentException("課程時間為1-13");
        }
        if(endPeriod < 1 || endPeriod > 13){
            throw new IllegalArgumentException("課程時間為1-13");
        }
        this.courseID = courseID;
        this.name = name;
        this.teacher = teacher;
        this.classroom = classroom;
        this.credit = credit;
        this.dayOfWeek = dayOfWeek;
        this.startPeriod = startPeriod;
        this.endPeriod = endPeriod;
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
        return startPeriod;
    }

    public int getEndPeriod(){
        return endPeriod;
    }

    public String getCourseID(){
        return courseID;
    }

    public int getDayOfWeek(){
        return dayOfWeek;
    }

    public CourseTypes getCourseType() {
        return courseTypes;
    }

    public String getCourseTypeLabel() {
        return courseTypes.getLabel();
    }
}