public class Demonstrator extends Instructor {
    public Demonstrator(String name, char gender, int age) {
        super(name, gender, age);
    }

    //if specialism is 2 then true returned otherwise false.
    public boolean canTeach(Subject subject) {
        int spec = subject.getSpecialism();
        return spec == 2;
    }
}
