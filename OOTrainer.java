public class OOTrainer extends Instructor {
    public OOTrainer(String name, char gender, int age) {
        super(name, gender, age);
    }

    public boolean canTeach(Subject subject) {
        int spec = subject.getSpecialism();
        return spec == 1 || spec == 2 || spec == 3;
    }
}