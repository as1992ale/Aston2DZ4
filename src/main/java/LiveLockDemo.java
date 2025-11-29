public class LiveLockDemo {

    private static volatile boolean workDone1 = false;
    private static volatile boolean workDone2 = false;

    public static void main(String[] args) {
        System.out.println("Демонстрация LiveLock...");

        Thread thread1 = new Thread(() -> {
            while (!workDone1) {
                System.out.println("Поток 1: жду завершения работы потока 2");

                // Вежливо уступаем ресурсы
                Thread.yield();

                // Ждем пока второй поток закончит работу
                if (workDone2) {
                    workDone1 = true;
                    System.out.println("Поток 1: работа завершена!");
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            while (!workDone2) {
                System.out.println("Поток 2: жду завершения работы потока 1");

                // Вежливо уступаем ресурсы
                Thread.yield();

                // Ждем пока первый поток закончит работу
                if (workDone1) {
                    workDone2 = true;
                    System.out.println("Поток 2: работа завершена!");
                }
            }
        });

        thread1.start();
        thread2.start();

        // Даем потокам поработать некоторое время
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Останавливаем потоки
        thread1.interrupt();
        thread2.interrupt();

        System.out.println("LiveLock произошел - потоки вечно ждут друг друга!");
    }
}