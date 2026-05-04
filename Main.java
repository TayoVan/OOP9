public class Main {
    public static void main(String[] args) {
        MyArrayList arrayList = new MyArrayList();
        arrayList.menu();
        MyArrayList arrayList1 = new MyArrayList();
        arrayList1.menu();
        System.out.println(arrayList.compareTo(arrayList1));
        System.out.println(arrayList.compare(arrayList,arrayList1));
}
}
