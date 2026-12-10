import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Schedule {
    private final List<Course> courses = new ArrayList<>();

    public boolean overlaps(Course course) {
        TimeSlot candidate = Objects.requireNonNull(course, "課程不得為空").getTimeSlot();
        for (Course existing : courses) {
            if (existing.getTimeSlot().overlaps(candidate)) {
                return true;
            }
        }
        return false;
    }
    
    public void addCourse(Course c){
        if(!overlaps(c)){
            courses.add(c);
            System.out.println("課程新增成功");
        }
        else{
            System.out.println("課程新增失敗，存在衝堂");
        }
    }

    public void removeCourse(String courseID) {
        boolean removed = courses.removeIf(course -> Objects.equals(course.getCourseID(), courseID));
        if (removed) {
            System.out.println("課程刪除成功");
        } else {
            System.out.println("此課程不存在課表中");
        }
    }

    public List<Course> getCourses() {
        return List.copyOf(courses);
    }
}
