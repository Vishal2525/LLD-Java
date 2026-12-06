class Animals{

    public void eat(){
        System.err.println("Animal is eating");
    }
}

class Dog extends Animals{

    public void bark(){
        
        System.out.println("Dog is Barking");
    }


}

public class Inheritance {
    public static void main(String[] args) {
        Dog dog=new Dog();
        dog.eat();
        dog.bark();
    }
}
