import java.io.*;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Scanner;

public class MyArrayList<T> implements Comparable, Comparator {
    private ArrayNode head;
    private ArrayNode tail;
    private final int BLOCK_SIZE = 5;
    private int totalSize;
    private final int MAX_CAPACITY = 20;

    public MyArrayList() {
        super();
        if (BLOCK_SIZE <= 0) {
            throw new InvalidBlockSize(BLOCK_SIZE);
        }
        this.head = new ArrayNode(BLOCK_SIZE);
        this.tail = head;
        this.totalSize = 0;
    }
    public void menu() {
    Scanner scanner = new Scanner(System.in);
    boolean run = true;
        while (run) {
        System.out.println("\nОберіть дію:");
        System.out.println("1. Додати елемент в кінець");
        System.out.println("2. Додати елемент за індексом");
        System.out.println("3. Отримати елемент за індексом");
        System.out.println("4. Видалити елемент за індексом");
        System.out.println("5. Показати метрики (Size & Capacity)");
        System.out.println("6. Вивести весь список");
        System.out.println("7. Очистити список");
        System.out.println("8. Записати ліст у файл");
        System.out.println("9. Прочитати файл у якому записаний ліст");
        System.out.println("10. Вихід");
        System.out.print("Ваш вибір: ");
        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            if (choice < 9) {
                switch (choice) {
                    case 1:
                        System.out.print("Введіть значення елемента: ");
                        int valEnd = scanner.nextInt();
                        add(valEnd);
                        System.out.println("Додано успішно.");
                        scanner.nextLine();
                        break;
                    case 2:
                        try {
                            System.out.print("Введіть індекс: ");
                            int idxAdd = scanner.nextInt();
                            System.out.print("Введіть значення: ");
                            Object valIdx = scanner.nextInt();
                            if (valIdx.equals("null")) {
                                throw new NullElement();
                            }
                            addAt(idxAdd, valIdx);
                            System.out.println("Додано успішно.");
                            scanner.nextLine();
                            break;
                        } catch (InvalidIndex e) {
                            System.out.println(e.getMessage());
                        }
                        break;
                    case 3:
                        System.out.print("Введіть індекс: ");
                        int idxGet = scanner.nextInt();
                        Object result = get(idxGet);
                        System.out.println("Значення за індексом " + idxGet + ": " + result);
                        break;
                    case 4:
                        System.out.print("Введіть індекс для видалення: ");
                        int idxRem = scanner.nextInt();
                        remove(idxRem);
                        System.out.println("Видалено успішно.");
                        scanner.nextLine();
                        break;
                    case 5:
                        System.out.println("Метрики структури:");
                        System.out.println("- Поточний розмір (Size): " + size());
                        System.out.println("- Загальна місткість (Capacity): " + capacity());
                        scanner.nextLine();
                        break;
                    case 6:
                        print();
                        break;
                    case 7:
                        clear();
                        System.out.println("Список очищено.");
                        scanner.nextLine();
                        break;
                    case 8:
                        write();
                    case 9:
                        read();
                    case 10:
                        run = false;
                }
            } else {
                System.out.println("Помилка: Введіть число від 0 до 8.");
                scanner.nextLine();
            }
        } catch (InputMismatchException e) {
            System.out.println("Не вірно вказано значення");
            break;
        }
    }
    }
    public int size() {
        return totalSize;
    }
    public void write() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Введіть назву файлу: ");
        String name_file = sc.nextLine();
        try (BufferedWriter fw = new BufferedWriter(new FileWriter(name_file))){
            fw.write(head.toString());
        } catch (IOException e) {
            System.out.println("Не вірно вказано назву файлу! " + e.getMessage());
        }
    }
    public void read() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Введіть назву файлу: ");
        String name_file = sc.nextLine();
        try (BufferedReader fr = new BufferedReader(new FileReader(name_file))){
            String s;
            while ((s = fr.readLine()) != null) {
                System.out.println(s);
            }
        } catch (IOException e) {
            System.out.println("Не вірно вказано назву файлу! " + e.getMessage());
        }
    }
    public int capacity() {
        int blocksCount = 0;
        ArrayNode current = head;
        while (current != null) {
            blocksCount++;
            current = current.next;
        }
        return blocksCount * BLOCK_SIZE;
    }

    public void add(Object value) {
        if (value == null) {
            throw new NullElement();
        }
        if (totalSize >= MAX_CAPACITY) {
            throw new BlockAllocation(totalSize, MAX_CAPACITY);
        }
        if (tail.count == BLOCK_SIZE) {
            ArrayNode newNode = new ArrayNode(BLOCK_SIZE);
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }

        tail.data[tail.count] = value;
        tail.count++;
        totalSize++;
    }

    public void addAt(int index, Object value) {
        if (totalSize == 0 && index != 0) {
            throw new EmptyList("addAt");
        }
        if (index < 0 || index > totalSize) {
            throw new InvalidIndex(index, totalSize);
        }
        if (index == totalSize) {
            add(value);
            return;
        }
        add("temp");
        for (int i = totalSize - 1; i > index; i--) {
            set(i, get(i - 1));
        }
        set(index, value);
    }
        public Object get(int index) {
            if (totalSize == 0) {
                throw new EmptyList("get");
            }

            if (index < 0 || index >= totalSize) {
                throw new InvalidIndex(index, totalSize);
            }

            ArrayNode current = head;
            int relativeIndex = index;

            while (current != null && relativeIndex >= current.count) {
                relativeIndex -= current.count;
                current = current.next;
            }

            if (current == null) {
                throw new InvalidIndex(index, totalSize);
            }

            return current.data[relativeIndex];
    }
    public void set(int index, Object value) {
        if (totalSize == 0) {
            throw new EmptyList("set");
        }

        if (index < 0 || index >= totalSize) {
            throw new InvalidIndex(index, totalSize);
        }
        ArrayNode current = head;
        int relativeIndex = index;

        while (current != null && relativeIndex >= current.count) {
            relativeIndex -= current.count;
            current = current.next;
        }

        if (current == null) {
            throw new InvalidIndex(index, totalSize);
        }

        current.data[relativeIndex] = value;
    }
    public void remove(int index) {
        if (totalSize == 0) {
            throw new EmptyList("remove");
        }
        if (index < 0 || index >= totalSize) {
            throw new InvalidIndex(index, totalSize);
        }
        for (int i = index; i < totalSize - 1; i++) {
            set(i, get(i + 1));
        }
        tail.count--;
        totalSize--;
        if (tail.count == 0 && tail != head) {
            tail = tail.prev;
            tail.next = null;
        }
    }
    public void clear() {
        head = new ArrayNode(BLOCK_SIZE);
        tail = head;
        totalSize = 0;
    }
    public void print() {
        System.out.print("List: [ ");
        for (int i = 0; i < totalSize; i++) {
            System.out.print(get(i) + " ");
        }
        System.out.println("] (Size: " + size() + ", Capacity: " + capacity() + ")");
    }
    public void sort(Comparator<T> comparator) {
        for (int i = 0; i < totalSize - 1; i++) {
            for (int j = 0; j < totalSize - i - 1; j++) {

                T a = (T) get(j);
                T b = (T) get(j + 1);

                if (comparator.compare(a, b) > 0) {
                    swap(j, j + 1);
                }
            }
        }
    }public void swap(int i, int j) {
        T temp = (T) get(i);
        set(i, get(j));
        set(j, temp);
    }
    @Override
    public int compare(Object o1, Object o2) {
        return 0;
    }
    public int compare(int o1, int o2) {
        return 0;
    }
    @Override
    public int compareTo(Object o) {
        return 0;
    }
}