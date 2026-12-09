public enum CourseTypes {
    REQUIRED("必修"),
    ELECTIVE("選修");

    private final String label;

    CourseTypes(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}