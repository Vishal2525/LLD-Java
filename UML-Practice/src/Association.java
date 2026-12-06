
class Teacher{
    public String teacher;
    public Teacher(String teacher){
        this.teacher=teacher;
    }
     
    String getteacher(){
        return teacher;
    }
}

class Student{
    public String student;
    
    public Student(String name){
        student=name;
    }
    void study(Teacher teacher){
        System.out.println(student+" Study from "+teacher.getteacher());
    }
    
}

public class Association {
    public static void main(String[] args) {
        Teacher teacher=new Teacher("Neha");
        Student student=new Student("Rohan");
        student.study(teacher);
        
    }
    
}
