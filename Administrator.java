import java.util.Random;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.HashMap;

public class Administrator {
    private School school;
    private Random rand;
    private HashMap<Integer, Subject> subjectMap = new HashMap<>();
    private HashMap<String, Student> studentMap = new HashMap<>();
    private HashMap<String, Instructor> instructorMap = new HashMap<>();


    public Administrator() {

        this.rand = new Random();
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("java Administrator <file> <days>");
            return;
        }

        String filename = args[0];
        int days = Integer.parseInt(args[1]);

        Administrator admin = new Administrator();

        if (filename.endsWith(".save.txt")) {
            admin.loadSimulation(filename);
        } else {
            admin.loadConfiguration(filename);
        }

        admin.run(days);
    }
    //using __Map.put would easily let me access objects created using keys
    public void parseConfigLine(String line) {
        try {
            String[] parts = line.split(":");

            if (parts.length != 2) {
                throw new IllegalArgumentException("Malformed line: " + line);
            }
            String type = parts[0].trim(); //ridding of whitespace
            String[] content = parts[1].split(",");

            if (type.equals("school")) {
                if (content.length < 1) {
                    throw new IllegalArgumentException("Invalid school line");
                }
                school = new School(content[0].trim());
            } else if (type.equals("subject")) {
                if (content.length != 4) {
                    throw new IllegalArgumentException("Invalid subject line: " + line);
                }
                Subject subject = new Subject(
                        Integer.parseInt(content[1].trim()),
                        Integer.parseInt(content[2].trim()),
                        Integer.parseInt(content[3].trim()),
                        content[0].trim()
                );
                school.add(subject);
                subjectMap.put(subject.getID(), subject);
            } else if (type.equals("student")) {
                if (content.length != 3) {
                    throw new IllegalArgumentException("Invalid student line: " + line);
                }
                Student student = new Student(
                        content[0].trim(),
                        content[1].trim().charAt(0),
                        Integer.parseInt(content[2].trim())
                );

                school.add(student);
                studentMap.put(student.getName(), student);
            } else if (type.equals("certificates")) {
                Student s = studentMap.get(content[0]);

                for (int i = 1; i < content.length; i++) {
                    s.getCertificates().add(Integer.parseInt(content[i]));
                }
            } else if (type.equals("Teacher")) {
                Instructor teacher = new Teacher(
                        content[0].trim(),
                        content[1].trim().charAt(0),
                        Integer.parseInt(content[2].trim()
                        ));

                school.add(teacher);
                instructorMap.put(teacher.getName(), teacher);
            } else if (type.equals("Demonstrator")) {
                Instructor demonstrator = new Demonstrator(
                        content[0].trim(),
                        content[1].trim().charAt(0),
                        Integer.parseInt(content[2].trim()
                        ));

                school.add(demonstrator);
                instructorMap.put(demonstrator.getName(), demonstrator);
            } else if (type.equals("OOTrainer")) {
                Instructor ootrainer = new OOTrainer(
                        content[0].trim(),
                        content[1].trim().charAt(0),
                        Integer.parseInt(content[2].trim()
                        ));

                school.add(ootrainer);
                instructorMap.put(ootrainer.getName(), ootrainer);
            } else if (type.equals("GUITrainer")) {
                Instructor guitrainer = new GUITrainer(
                        content[0].trim(),
                        content[1].trim().charAt(0),
                        Integer.parseInt(content[2].trim()
                        ));

                school.add(guitrainer);
                instructorMap.put(guitrainer.getName(), guitrainer);
            } else if (type.equals("course")) {
                int subjectID = Integer.parseInt(content[0].trim());
                int daysUntilStarts = Integer.parseInt(content[1].trim());
                int daysToRun = Integer.parseInt(content[2].trim());
                boolean cancelled = Boolean.parseBoolean(content[3].trim());
                String instructorName = content[4].trim();

                Subject subject = subjectMap.get(subjectID);

                Course course = new Course(subject, daysUntilStarts);

                course.setDaysToRun(daysToRun);
                course.setCancelled(cancelled);

                //instructor assignment
                if (!instructorName.equals("null")) {
                    Instructor i = instructorMap.get(instructorName);
                    course.setInstructor(i);
                }

                //student assignment
                if (content.length > 5 && !content[5].isEmpty()) {
                    String[] students = content[5].split("\\|");

                    for (String name : students) {
                        Student s = studentMap.get(name);
                        course.enrolStudent(s);
                    }
                }

                school.add(course);

            } else {
                throw new IllegalArgumentException("Unknown type: " + type);
            }
        } catch (Exception e) {
            System.out.println("Error parsing line " + line);
            System.out.println(e.getMessage());
        }
    }

    public void loadConfiguration(String filename) {
        try (BufferedReader b = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = b.readLine()) != null) {
                parseConfigLine(line);
            }
        } catch (IOException e) {
            System.out.println("Error in reading file: " + e.getMessage());
        }
    }

    public void loadSimulation(String filename) {
        System.out.println("Loading saved simulation");
        loadConfiguration(filename);
    }

    public void saveSimulation(String filename) {
        String fname = filename + ".save.txt";

        try (BufferedWriter b = new BufferedWriter(new FileWriter(fname))) {
            //writing the school name to file
            b.write("school:" + school.getName());
            b.newLine();

            //writing the subjects
            for (Subject su : school.getSubjects()) {
                b.write("subject:" +
                        su.getDescription() + "," +
                        su.getID() + "," +
                        su.getSpecialism() + "," +
                        su.getDuration());
                b.newLine();
            }

            // students
            for (Student s : school.getStudents()) {
                b.write("student:" +
                        s.getName() + "," +
                        s.getGender() + "," +
                        s.getAge());
                b.newLine();

                //adding the certificates for each student
                if (!s.getCertificates().isEmpty()) {
                    StringBuilder certif = new StringBuilder();
                    certif.append("certificates:").append(s.getName());

                    for (int id : s.getCertificates()) {
                        certif.append(",").append(id);
                    }

                    b.write(certif.toString());
                    b.newLine();
                }
            }

            //adding Instructors
            for (Instructor i : school.getInstructors()) {
                String type;

                if (i instanceof Teacher) {
                    type = "Teacher";
                } else if (i instanceof Demonstrator) {
                    type = "Demonstrator";
                } else if (i instanceof OOTrainer) {
                    type = "OOTrainer";
                } else if (i instanceof GUITrainer) {
                    type = "GUITrainer";
                } else {
                    type = "Unknown";
                }

                b.write(type + ":" +
                        i.getName() + "," +
                        i.getGender() + "," +
                        i.getAge());
                b.newLine();
            }

            //Adding the courses
            for (Course c : school.getCourses()) {
                String instructorName;

                if (c.hasInstructor()) {
                    instructorName = c.getInstructor().getName();
                } else {
                    instructorName = "null";
                }

                StringBuilder studentsLine = new StringBuilder();
                for (Student s : c.getStudentsList()) {
                    if (studentsLine.length() > 0) {
                        studentsLine.append("|");
                    }
                    studentsLine.append(s.getName());
                }

                b.write("course:" +
                        c.getSubject().getID() + "," +
                        c.getDaysUntilStarts() + "," +
                        c.getDaysToRun() + "," +
                        c.isCancelled() + "," +
                        instructorName + "," +
                        studentsLine);
                b.newLine();
            }
            b.flush();
        } catch (IOException e) {
            System.out.println("Error saving simulation: " + e.getMessage());
        }

    }


    public void admitStudents() {
        int num = rand.nextInt(3);
        for (int i = 0 ; i < num ; i++) {
            int female = rand.nextInt(2);
            char gender;
            if (female == 1) {
                gender = 'F';
            } else {
                gender = 'M';
            }
            int age = 18 + rand.nextInt(10);
            Student s = new Student("Student" + rand.nextInt(100), gender, age);
            school.add(s);
        }
    }

    public void admitInstructors() {
        double p = rand.nextDouble();
        Instructor i = null;
        if (p < 0.2) {
            i = new Teacher("Teacher" + rand.nextInt(100), 'F', 20);
        } else if (p < 0.3) {
            i = new Demonstrator("Demonstrator" + rand.nextInt(100), 'F', 30);
        } else if (p < 0.35) {
            i = new OOTrainer("OOTrainer" + rand.nextInt(100), 'M', 35);
        } else if (p < 0.4) {
            i = new GUITrainer("GUITrainer" + rand.nextInt(100), 'F', 40);
        }
        if (i != null) {
            school.add(i);
        }

    }
    public boolean studentEnrolled(Student s) {
        for (Course c : school.getCourses()) {
            if (c.getStudentsList().contains(s)) {
                return true;
            }
        }
        return false;
    }
    public void endOfDayUpdates() {
        for (Instructor i : school.getInstructors()) {
            if (i.getAssignedCourse() == null && rand.nextDouble() < 0.2) {
                school.remove(i);
            }
        }


        school.getStudents().removeIf(s -> {
            boolean allCertificates = true;
            for (Subject sub : school.getSubjects()) {
                if (s.hasCertificate(sub)) {
                    allCertificates = false;
                    break;
                }
            }

            if (allCertificates) {
                return true;
            }
            return (!studentEnrolled(s) && rand.nextDouble() < 0.05);
        });
    }

    public void simulateDays() {
        admitStudents();
        admitInstructors();
        school.aDayAtSchool();
        endOfDayUpdates();
    }

    public void run() {
        int day = 1;
        while (true) {
            simulateDays();
            day++;
        }
    }

    public void run(int days) {
        for (int day = 1 ; day <= days ; day++) {
            System.out.println("Day " + day);
            System.out.println(school);
            simulateDays();


        }
    }
}
