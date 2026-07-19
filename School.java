import java.util.ArrayList;

public class School {
    private String name;
    private ArrayList<Student> students;
    private ArrayList<Instructor> instructors;
    private ArrayList<Subject> subjects;
    private ArrayList<Course> courses;

    public School(String name) {
        this.name = name;
        students = new ArrayList<>();
        instructors = new ArrayList<>();
        subjects = new ArrayList<>();
        courses = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void add(Student s) {
        students.add(s);
    }

    public void add(Instructor i) {
        instructors.add(i);
    }

    public void add(Subject su) {
        subjects.add(su);
    }

    public void add(Course c) {
        courses.add(c);
    }

    public void remove(Student s) {
        students.remove(s);
    }

    public void remove(Instructor i) {
        instructors.remove(i);
    }

    public void remove(Subject su) {
        subjects.remove(su);
    }

    public void remove(Course c) {
        courses.remove(c);
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<Instructor> getInstructors() {
        return instructors;
    }

    public ArrayList<Subject> getSubjects() {
        return subjects;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public String toString() {

        StringBuilder info = new StringBuilder("School: " + name + "\n");
        info.append("\nCourses:\n");

        for (Course c : courses) {
            info.append("Course: ").append(c.getSubject().getDescription()).append("\n");
            info.append("  Status: ").append(c.getStatus()).append("\n");
            info.append("  Students: ");

            for (Student s : c.getStudentsList()) {
                info.append(s.getName()).append(" ");
            }
            info.append("\n");
            info.append("  Instructors: ").append(c.getInstructor().getName()).append("\n");
        }




    return info.toString();
    }

    //helper method to check if a student is enrolled on a course or not
    public boolean studentEnrolled(Student s) {
        for (Course c : courses) {
            if (c.getStudentsList().contains(s)) {
                return true;
            }
        }
        return false;
    }

    public void aDayAtSchool() {
        for (Subject su : subjects) {
            boolean exist = false;
            for (Course c : courses) {
                if (c.getSubject() == su && c.getStatus() != 0 && !c.isCancelled()) {
                    exist = true;
                    break;
                }
            }
            if (!exist) {
                courses.add(new Course(su,2));
            }
        }

        for (Course c : courses) {
            if (!c.hasInstructor()) {
                for (Instructor i : instructors) {
                    if (i.getAssignedCourse() == null && i.canTeach(c.getSubject())) {
                        c.setInstructor(i);
                        break;
                    }
                }
            }
        }

        for (Student s : students) {
            for (Course c : courses) {
                if (!studentEnrolled(s) && s.hasCertificate(c.getSubject()) && c.getStatus() < 0) {
                    c.enrolStudent(s);
                    break;
                }
            }
        }

        for (Course c : courses) {
            c.aDayPasses();
        }

        courses.removeIf(c -> c.getStatus() == 0 || c.isCancelled());



    }


}
