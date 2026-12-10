import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("課表管理系統");
        Console console = System.console();
        try (Scanner input = console == null ? new Scanner(System.in, StandardCharsets.UTF_8) : new Scanner(console.reader())) {
            Map<String, Student> students = new LinkedHashMap<>();
            Student student = selectStudent(input, students);

            while (true) {
                System.out.printf("%n目前學生 %s（%s）%n", student.getName(), student.getStudentID());
                System.out.println("1. 加選課程\n2. 退選課程\n3. 查看課表\n4. 切換或新增學生\n0. 離開");
                switch (readLine(input, "請選擇功能")) {
                    case "1":
                        student.addCourse(readCourse(input));
                        break;
                    case "2":
                        student.removeCourse(readRequired(input, "請輸入要退選的課號"));
                        break;
                    case "3":
                        printSchedule(student);
                        break;
                    case "4":
                        student = selectStudent(input, students);
                        break;
                    case "0":
                        System.out.println("已離開課表管理系統。");
                        return;
                    default:
                        System.out.println("請輸入 0 到 4 的選項。");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\n已結束輸入，離開課表管理系統。");
        }
    }

    private static Student selectStudent(Scanner input, Map<String, Student> students) {
        if (!students.isEmpty()) {
            System.out.println("\n已建立的學生");
            for (Student student : students.values()) {
                System.out.printf("%s %s%n", student.getStudentID(), student.getName());
            }
            System.out.println("輸入既有學號可切換學生，輸入新學號可新增學生。");
        }

        String studentID = readRequired(input, "請輸入學號");
        Student student = students.get(studentID);
        if (student == null) {
            String name = readRequired(input, "請輸入姓名");
            student = new Student(studentID, name);
            students.put(studentID, student);
        }
        return student;
    }

    private static Course readCourse(Scanner input) {
        String courseID = readRequired(input, "課號");
        String name = readRequired(input, "課名");
        String teacher = readLine(input, "授課教師（可留空）");
        String classroom = readLine(input, "教室（可留空）");
        int credit = readInt(input, "學分（非負整數）", 0, Integer.MAX_VALUE);
        int dayOfWeek = readInt(input, "上課日（1＝星期一，7＝星期日）", 1, 7);
        int startPeriod = readInt(input, "起始節次（1～13）", 1, 13);
        int endPeriod = readInt(input, "結束節次（" + startPeriod + "～13）", startPeriod, 13);
        int typeChoice = readInt(input, "課程類型（1＝必修，2＝選修）", 1, 2);
        CourseTypes type = typeChoice == 1 ? CourseTypes.REQUIRED : CourseTypes.ELECTIVE;
        return new Course(courseID, name, teacher, classroom, credit, dayOfWeek, startPeriod, endPeriod, type);
    }

    private static void printSchedule(Student student) {
        List<Course> courses = new ArrayList<>(student.getSchedule().getCourses());
        courses.sort(Comparator.comparingInt(Course::getDayOfWeek).thenComparingInt(Course::getStartPeriod));

        System.out.printf("%n%s（%s）的課表%n", student.getName(), student.getStudentID());
        if (courses.isEmpty()) {
            System.out.println("目前沒有課程。");
        }
        for (Course course : courses) {
            String day = DayOfWeek.of(course.getDayOfWeek()).getDisplayName(TextStyle.FULL, Locale.TRADITIONAL_CHINESE);
            int start = course.getStartPeriod();
            int end = course.getEndPeriod();
            String periods = start == end ? String.valueOf(start) : start + "～" + end;
            System.out.printf("%s %s｜%s｜%d 學分｜%s第 %s 節｜教師 %s｜教室 %s%n",
                    course.getCourseID(), course.getName(), course.getCourseTypeLabel(), course.getCredit(),
                    day, periods, course.getTeacher().isEmpty() ? "未填" : course.getTeacher(),
                    course.getClassroom().isEmpty() ? "未填" : course.getClassroom());
        }
        System.out.printf("總學分 %d%n", student.getTotalCredits());
    }

    private static String readLine(Scanner input, String prompt) {
        System.out.print(prompt + " > ");
        System.out.flush();
        return input.nextLine().strip();
    }

    private static String readRequired(Scanner input, String prompt) {
        while (true) {
            String value = readLine(input, prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("此欄不可空白，請重新輸入。");
        }
    }

    private static int readInt(Scanner input, String prompt, int min, int max) {
        while (true) {
            String value = readLine(input, prompt);
            int number;
            try {
                number = Integer.parseInt(value);
            } catch (NumberFormatException error) {
                System.out.println("請輸入有效的整數。");
                continue;
            }
            if (number >= min && number <= max) {
                return number;
            }
            System.out.println("數字超出範圍，請重新輸入。");
        }
    }
}
