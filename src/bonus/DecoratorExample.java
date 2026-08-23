package bonus;

// 1. interfejs

interface Coffee {
    double getCost();
    String getDescription();
}


// 2. konkretni implementacii na toj interfejs

class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 50.0;
    }

    @Override
    public String getDescription() {
        return "simple coffee";
    }
}

class ExpensiveCoffee implements Coffee {
    @Override
    public double getCost() {
        return 250.0;
    }

    @Override
    public String getDescription() {
        return "expensive coffee";
    }
}


// 3. bazicen dekorator - abstraktna klasa sto go implementira interfejsot

abstract class CoffeeDecorator implements Coffee {
    protected Coffee wrapped;

    public CoffeeDecorator(Coffee wrapped) {
        this.wrapped = wrapped;
    }
}


// 4. konkretni dekoratori

class MilkDecorator extends CoffeeDecorator{
    public MilkDecorator(Coffee wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 50.0;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + milk";
    }
}

class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee wrapped) {
        super(wrapped);
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 20.0;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + sugar";
    }
}

public class DecoratorExample {
    public static void main(String[] args) {
        Coffee coffee = new SimpleCoffee();
        System.out.println(coffee.getDescription() + " -> " + coffee.getCost());

        Coffee withMilk = new MilkDecorator(coffee);

        Coffee withMilkAndSugar = new SugarDecorator(new MilkDecorator(coffee));
//        Coffee withMilkAndSugar = new MilkDecorator(new SugarDecorator(coffee));
        System.out.println(withMilkAndSugar.getDescription() + " -> " + withMilkAndSugar.getCost());

        Coffee expensiveCoffee = new ExpensiveCoffee();

        Coffee withSugar = new SugarDecorator(expensiveCoffee);
        System.out.println(withSugar.getDescription() + " -> " + withSugar.getCost());
    }
}