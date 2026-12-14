# TimetableManager

TimetableManager 是以 Java 撰寫的終端機課表管理程式。一次執行可用學號建立與切換多位學生。每位學生可以手動新增課程、依課號退選，以及查看按星期與節次排列的課表及總學分。新增課程時，程式會檢查是否與目前學生的已選課程衝堂。

## 1. 類別關係

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args) void$
        -selectStudent(Scanner input, Map students) Student$
        -readCourse(Scanner input) Course$
        -printSchedule(Student student) void$
        -readLine(Scanner input, String prompt) String$
        -readRequired(Scanner input, String prompt) String$
        -readInt(Scanner input, String prompt, int min, int max) int$
    }

    class Student {
        -String studentID
        -String name
        -Schedule schedule
        +Student(String studentID, String name)
        +getStudentID() String
        +getName() String
        +getSchedule() Schedule
        +addCourse(Course course) void
        +removeCourse(String courseID) void
        +getTotalCredits() int
    }

    class Schedule {
        -List~Course~ courses
        +overlaps(Course course) boolean
        +addCourse(Course c) void
        +removeCourse(String courseID) void
        +getCourses() List~Course~
    }

    class Course {
        -String courseID
        -String name
        -String teacher
        -String classroom
        -int credit
        -TimeSlot timeSlot
        -CourseTypes courseTypes
        +Course(String, String, String, String, int, int, int, int, CourseTypes)
        +getCourseID() String
        +getName() String
        +getTeacher() String
        +getClassroom() String
        +getCredit() int
        +getTimeSlot() TimeSlot
        +getDayOfWeek() int
        +getStartPeriod() int
        +getEndPeriod() int
        +getCourseType() CourseTypes
        +getCourseTypeLabel() String
    }

    class TimeSlot {
        -int dayOfWeek
        -int startPeriod
        -int endPeriod
        +TimeSlot(int dayOfWeek, int startPeriod, int endPeriod)
        +getDayOfWeek() int
        +getStartPeriod() int
        +getEndPeriod() int
        +overlaps(TimeSlot other) boolean
    }

    class CourseTypes {
        <<enumeration>>
        REQUIRED
        ELECTIVE
        -String label
        -CourseTypes(String label)
        +getLabel() String
    }

    Main ..> Student : 依學號建立與切換
    Main ..> Schedule : 讀取課表
    Main ..> Course : 建立與顯示課程
    Main ..> CourseTypes : 解析必選修選項
    Student "0..1" *-- "1" Schedule : 建立個人課表
    Student ..> Course : 傳入課程與讀取學分
    Schedule "0..*" o-- "0..*" Course : 收納已選課程
    Schedule ..> TimeSlot : 判斷時段重疊
    Course "0..1" *-- "1" TimeSlot : 建立上課時段
    Course "0..*" --> "1" CourseTypes : 記錄必修或選修
```

類別框列出欄位、建構子和方法。`+` 表示 `public`，`-` 表示 `private`，帶底線的方法是 `static`。`Main` 用來管理學生的 `Map<String, Student>` 是 `main()` 的區域變數，因此圖中透過依賴箭頭呈現 `Main` 對 `Student` 的使用。

| 圖示 | 在本程式中的含義 |
| --- | --- |
| 實心菱形（組合） | 每個 `Student` 建立並持有一份 `Schedule`，每個 `Course` 建立並持有一個 `TimeSlot`。`Schedule` 與 `TimeSlot` 也能獨立建立，因此擁有者那端標示 `0..1`。 |
| 空心菱形（聚合） | 一份 `Schedule` 可以收納零到多筆 `Course`。`Course` 由呼叫方建立，也可以傳給不同的課表。 |
| 實線箭頭（關聯） | 每門課持有一個 `CourseTypes` 列舉值，同一個列舉值可以供多門課使用。 |
| 虛線箭頭（依賴） | 箭頭起點會使用指向的類別。例如 `Student` 透過 `Course.getCredit()` 加總學分，`Schedule` 透過 `TimeSlot.overlaps()` 檢查衝堂。 |

| 類別 | 負責的工作 | 原始碼 |
| --- | --- | --- |
| `Main` | 依學號管理多位學生，操作選單並排序與顯示目前的課表 | [Main.java](Main.java) |
| `Student` | 保存學生資料和個人課表，提供加退選及學分合計 | [Student.java](Student.java) |
| `Schedule` | 管理已選課程，執行衝堂檢查與依課號移除 | [Schedule.java](Schedule.java) |
| `Course` | 保存課號、課名、教師、教室、學分、時段與必選修類型 | [Course.java](Course.java) |
| `TimeSlot` | 保存上課日和節次，驗證時段並判斷兩個時段是否重疊 | [TimeSlot.java](TimeSlot.java) |
| `CourseTypes` | 定義必修和選修，以及對應的中文標籤 | [CourseTypes.java](CourseTypes.java) |

## 2. 各檔案的內容

### `Main.java` 主程式

| 方法 | 內容 |
| --- | --- |
| `main(String[] args)` | 用 `Scanner` 讀取輸入，以 `LinkedHashMap<String, Student>` 依學號保存學生，再以迴圈和 `switch` 處理選單。選項 `1` 加選、`2` 退選、`3` 查看課表、`4` 切換或新增學生、`0` 離開。讀到輸入結束時也會結束程式。 |
| `selectStudent(Scanner input, Map<String, Student> students)` | 依建立順序列出已建立的學生。輸入既有學號時取得原本的 `Student`，輸入新學號時再讀取姓名並建立獨立課表。 |
| `readCourse(Scanner input)` | 依序讀取課號、課名、教師、教室、學分、上課日、起訖節次和必選修類型，再建立 `Course`。教師及教室可留空。 |
| `printSchedule(Student student)` | 複製課程清單，再依星期、起始節次排序。逐筆顯示課程資料，最後顯示 `Student.getTotalCredits()` 算出的總學分。 |
| `readLine()`、`readRequired()`、`readInt()` | 分別負責讀取一整行並去除前後空白、要求必填欄位，以及檢查整數格式與範圍。有誤時會要求重填該欄。 |

### `Student.java` 學生資料

`Student` 持有 `studentID`、`name` 和 `schedule` 三個欄位。建構子 `Student(String studentID, String name)` 會檢查學號與姓名是否為空，並為每位學生建立一份新的課表。

- `getStudentID()`、`getName()`、`getSchedule()` 分別取得學號、姓名和課表。
- `addCourse(Course course)` 和 `removeCourse(String courseID)` 將加退選交給這位學生的 `Schedule`。
- `getTotalCredits()` 逐筆讀取目前課表裡的 `Course.getCredit()` 並加總，所以加退選後查詢會得到更新後的學分。

### `Schedule.java` 課表管理

`Schedule` 用私有的 `List<Course>` 保存已選課程，實際使用的集合是 `ArrayList`。

- `overlaps(Course course)` 逐一比較新課程和已選課程的 `TimeSlot`。發現一筆衝堂就回傳 `true`，比完都沒有則回傳 `false`。
- `addCourse(Course c)` 呼叫 `overlaps()`，無衝堂才把課程放進清單，並顯示新增結果。
- `removeCourse(String courseID)` 用 `removeIf()` 移除所有相同課號的項目，依結果顯示一次成功或查無課程的訊息。
- `getCourses()` 用 `List.copyOf()` 回傳當下課程清單的唯讀快照，供主程式顯示及學分計算使用。

### `Course.java` 單筆課程

`Course` 保存 `courseID`（課號）、`name`（課名）、`teacher`（教師）、`classroom`（教室）、`credit`（學分）、`timeSlot`（上課時段）和 `courseTypes`（必修或選修）。建構子會拒絕負學分及 `null` 課程類型，並把星期和起訖節次交給 `TimeSlot` 建構子驗證。

- `getCourseID()`、`getName()`、`getTeacher()`、`getClassroom()`、`getCredit()` 取得各項課程資料。
- `getTimeSlot()` 取得完整時段。`getDayOfWeek()`、`getStartPeriod()`、`getEndPeriod()` 也可各自讀取時段內的欄位。
- `getCourseType()` 取得 `CourseTypes` 列舉值。`getCourseTypeLabel()` 透過 `CourseTypes.getLabel()` 取得畫面顯示用的中文名稱。

### `TimeSlot.java` 上課時段

`TimeSlot` 持有 `dayOfWeek`、`startPeriod` 和 `endPeriod`。建構子檢查星期為 `1` 至 `7`（星期一至星期日）、節次為 `1` 至 `13`，而且起始節次必須小於或等於結束節次。三個欄位建立後固定，可用 `getDayOfWeek()`、`getStartPeriod()`、`getEndPeriod()` 讀取。

`overlaps(TimeSlot other)` 在以下三個條件都成立時回傳 `true`。起始和結束節次都算上課時間，因此使用 `<=` 比較。

```java
dayOfWeek == other.dayOfWeek
    && startPeriod <= other.endPeriod
    && other.startPeriod <= endPeriod
```

| 目前已選 | 新課程 | 結果 |
| --- | --- | --- |
| 星期一第 2～4 節 | 星期一第 4～5 節 | 衝堂，兩門課共用第 4 節 |
| 星期一第 2～4 節 | 星期一第 5～6 節 | 可以新增，節次沒有重疊 |
| 星期一第 2～4 節 | 星期二第 2～4 節 | 可以新增，上課日不同 |

### `CourseTypes.java` 課程類型

`CourseTypes` 是列舉（`enum`），定義 `REQUIRED("必修")` 和 `ELECTIVE("選修")`。列舉的建構子把中文名稱存入 `label`，`getLabel()` 負責回傳畫面顯示用的文字。主程式將輸入的 `1` 對應成 `REQUIRED`，將 `2` 對應成 `ELECTIVE`。

## 3. 報告時可以追蹤的執行流程

1. **選擇學生。** `Main.selectStudent()` 依學號查找學生。新學號需要輸入姓名，由 `Student` 建構子建立個人 `Schedule`。選單 `4` 可以切回既有學生或新增另一位學生。
2. **加選課程。** `Main.readCourse()` 讀取資料並建立 `Course`，而 `Course` 建構子會建立對應的 `TimeSlot`。接著 `Student.addCourse()` 呼叫 `Schedule.addCourse()`，逐一用 `TimeSlot.overlaps()` 檢查，通過才加入課表。
3. **查看課表。** `Main.printSchedule()` 取得目前的課程清單，排序、顯示每門課，並呼叫 `Student.getTotalCredits()` 顯示總學分。
4. **退選課程。** `Main` 讀入課號，再由 `Student.removeCourse()` 呼叫 `Schedule.removeCourse()`。下次查看課表時，清單與總學分都會反映退選結果。

報告可以先用一句話交代分工，再以「第 4 節重疊」示範物件如何合作。`Main` 負責操作，`Student` 代表使用者，`Schedule` 管理課程清單，`Course` 保存課程資料，`TimeSlot` 判斷時段重疊，`CourseTypes` 提供固定的必選修選項。

## 4. 如何執行與示範

使用 JDK 11 或更新版本，在專案資料夾開啟終端機並執行以下指令。

```powershell
javac -encoding UTF-8 Main.java
java Main
```

先輸入學號 `S001` 和姓名「王小明」，再用下列資料操作。教師與教室可按 Enter 略過。

| 操作 | 課號與課名 | 學分 | 星期、起訖節次 | 類型 | 預期結果 |
| --- | --- | --- | --- | --- | --- |
| `1` 加選 | `CS101` 物件導向程式設計 | `3` | `1`、`2`、`4` | `1` 必修 | 新增成功 |
| `1` 加選 | `CS102` 程式設計實習 | `1` | `1`、`4`、`5` | `2` 選修 | 與 `CS101` 共用第 4 節，新增失敗 |
| `1` 加選 | `CS201` 資料庫導論 | `2` | `2`、`2`、`3` | `2` 選修 | 新增成功 |
| `3` 查看 | | | | | 顯示 `CS101`、`CS201`，總學分為 `5` |
| `2` 退選 | `CS101` | | | | 移除 `CS101` |
| `3` 查看 | | | | | 只顯示 `CS201`，總學分為 `2` |

接著可以示範不同學生的課表彼此獨立。

1. 輸入 `4`，以新學號 `S002` 和姓名「李小華」建立第二位學生。輸入 `3` 會看到空課表，總學分為 `0`。
2. 為 `S002` 加選星期二同一時段的 `CS201`，可以成功加選。接著退選 `S002` 的 `CS201`。
3. 輸入 `4` 並輸入 `S001`，再用 `3` 查看王小明的課表。`CS201` 仍在，總學分仍為 `2`。輸入 `0` 離開程式。

學生和課表資料保存在記憶體中，離開程式後會清除。每筆 `Course` 對應一個上課時段。
