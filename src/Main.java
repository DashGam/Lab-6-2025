import functions.*;
import functions.basic.*;
import functions.meta.*;
import java.io.*;
import threads.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("\n\nТестирование интегрирования");
        testIntegration();
        System.out.println("\n\nПоследовательная версия программы");
        nonThread();
        System.out.println("\n\nМногопоточная версия программы");
        simpleThreads();
        System.out.println("\n\nСложная многопоточная версия программы");
        complicatedThreads();
    }

    private static void testIntegration() {
        System.out.println("\nИнтегрирование экспоненты от 0 до 1");

        Function exp = new Exp();
        double theory = Math.E - 1;

        System.out.printf("Теоретическое значение: e - 1 = %.10f%n", theory);

        double[] steps = {0.1, 0.05, 0.01, 0.005, 0.001, 0.0005, 0.0001};
        double foundStep = -1;

        System.out.println("\nПроверка шагов:");
        System.out.println("Шаг\t\tИнтеграл");
        for (double step : steps) {
            double integral = Functions.integrate(exp, 0, 1, step);

            String calc = String.format("%.7f", integral);
            String th = String.format("%.7f", theory);

            boolean first6Match = calc.substring(0, 8).equals(th.substring(0, 8));

            boolean seventhDiffers = calc.charAt(8) != th.charAt(8);

            boolean is7thDigitDifference = first6Match && seventhDiffers;

            System.out.printf("%.4f\t%.7f%n", step, integral);

            if (is7thDigitDifference && foundStep == -1) {
                foundStep = step;
            }
        }
        if (foundStep != -1) {
            System.out.printf("\nНайден шаг: %.4f%n", foundStep);
            double integral = Functions.integrate(exp, 0, 1, foundStep);

            System.out.printf("Интеграл: %.7f%n", integral);
            System.out.printf("Теория:   %.7f%n", theory);
        } else {
            System.out.println("\nНе найден шаг с отличием в 7-м знаке.");
        }
    }

    private static void nonThread() {
        Task task = new Task();
        int tasksCount = 100;
        task.setTasksCount(tasksCount);
        Random random = new Random();

        System.out.println("Выполнение " + tasksCount + " заданий...");
        System.out.println("Source <левая граница> <правая граница> <шаг дискретизации>");
        System.out.println("Result <левая граница> <правая граница> <шаг дискретизации> <результат интегрирования>");

        for (int i = 0; i < tasksCount; i++) {

            double base = 1 + random.nextDouble() * 9;
            Log logFunction = new Log(base);
            task.setFunction(logFunction);

            double left = random.nextDouble() * 100;
            task.setLeft(left);

            double right = 100 + random.nextDouble() * 100;
            task.setRight(right);

            double step = random.nextDouble();
            task.setStep(step);

            System.out.printf("Source %.4f %.4f %.4f%n", left, right, step);
            try {
                double result = Functions.integrate(logFunction, left, right, step);
                System.out.printf("Result %.4f %.4f %.4f %.6f%n", left, right, step, result);
            } catch (IllegalArgumentException e) {
                System.out.printf("Result %.4f %.4f %.4f ERROR: %s%n", left, right, step, e.getMessage());
            }
        }
        System.out.println("Выполнено заданий: " + tasksCount);
    }

    private static void simpleThreads() {
        Task task = new Task();
        task.setTasksCount(100);

        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        // Попробуем изменить приоритеты
        //generatorThread.setPriority(Thread.MAX_PRIORITY);
        //integratorThread.setPriority(Thread.MIN_PRIORITY);

        generatorThread.start();
        integratorThread.start();

        try {
            generatorThread.join();
            integratorThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Выполнено заданий: " + task.getTasksCount());
    }
    private static void complicatedThreads() {
        Task task = new Task();
        task.setTasksCount(100);
        Semaphore semaphore = new Semaphore();

        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        // Можно изменять приоритеты для тестирования
        generator.setPriority(Thread.MAX_PRIORITY);
        integrator.setPriority(Thread.MIN_PRIORITY);

        generator.start();
        integrator.start();

        try {
            Thread.sleep(50);
            generator.interrupt();
            integrator.interrupt();
            generator.join(100);
            integrator.join(100);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (generator.isAlive()) {
            System.out.println("Generator все еще работает");
        }
        if (integrator.isAlive()) {
            System.out.println("Integrator все еще работает");
        }
    }
}
