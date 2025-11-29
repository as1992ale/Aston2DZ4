public class SequentialPrintDemo {

    private static final Object lock = new Object();
    private static volatile boolean isOnesTurn = true;
    private static volatile boolean running = true;

    public static void main(String[] args) {
        System.out.println("Демонстрация последовательного вывода 1 и 2...");

        Thread thread1 = new Thread(() -> {
            while (running) {
                synchronized (lock) {
                    // Ждем своей очереди
                    while (!isOnesTurn && running) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (running) {
                        System.out.println("1");
                        isOnesTurn = false;
                        lock.notifyAll();
                    }
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            while (running) {
                synchronized (lock) {
                    // Ждем своей очереди
                    while (isOnesTurn && running) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (running) {
                        System.out.println("2");
                        isOnesTurn = true;
                        lock.notifyAll();
                    }
                }
            }
        });

        thread1.start();
        thread2.start();

        // Даем потокам поработать 5 секунд
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Останавливаем потоки
        running = false;

        synchronized (lock) {
            lock.notifyAll();
        }

        try {
            thread1.join(1000);
            thread2.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Программа завершена.");
    }
}