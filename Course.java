import java.util.ArrayList;

public class Course {
    private Subject subject;
    private int daysUntilStarts;
    private int daysToRun;
    private ArrayList<Student> students;
    private Instructor instructor;
    private boolean cancelled;

    public Course(Subject subject, int daysUntilStarts) {
        this.subject = subject;
        this.daysUntilStarts = daysUntilStarts;
        this.daysToRun = subject.getDuration();
        students = new ArrayList<>();
    }

    public void setDaysToRun(int days) {
        this.daysToRun = days;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public int getDaysToRun() {
        return daysToRun;
    }

    public int getDaysUntilStarts() {
        return daysUntilStarts;
    }

    public Subject getSubject() {
        return subject;
    }

    public int getStatus() {
        if (daysUntilStarts > 0) {
            return -daysUntilStarts;
        }
        else if (daysToRun > 0) {
            return daysToRun;
        }
        else {
            return 0;
        }
    }

    public boolean enrolStudent(Student student) {
        if (daysUntilStarts <= 0) {
            return false;
        }

        if (students.size() >= 3) {
            return false;
        }

        students.add(student);
        return true;
    }

    public int getSize() {
        return students.size();
    }

    //returns an array instead of ArrayList, and converts ArrayList to Array
    public Student[] getStudents() {
        return students.toArray(new Student[0]);
    }

    public ArrayList<Student> getStudentsList() {
        return students;
    }

    public boolean setInstructor(Instructor instructor) {
        if (!instructor.canTeach(subject)) {
            return false;
        }

        this.instructor = instructor;
        instructor.assignCourse(this);//this being course
        return true;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public boolean hasInstructor() {
        return instructor != null;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void aDayPasses() {
        if (daysUntilStarts == 0) {
            if (students.isEmpty() || instructor == null) {
                cancelled = true;

                if (instructor != null) {
                    instructor.unassignCourse();
                }
                students.clear();
            }
        }

        if (daysUntilStarts > 0) {
            --daysUntilStarts;
        }
        else if (daysToRun > 0) {
            --daysToRun;

            if (daysToRun == 0) {
                for (Student s : students) {
                    s.graduate(subject);
                }
            }
        }
    }
}
