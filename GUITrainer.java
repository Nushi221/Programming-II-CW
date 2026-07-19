public class GUITrainer extends Instructor {
    public GUITrainer(String name, char gender, int age) {
        super(name, gender, age);
    }

    public boolean canTeach(Subject subject) {
        int spec = subject.getSpecialism();
        return spec == 1 || spec == 2 || spec == 4;
    }
}