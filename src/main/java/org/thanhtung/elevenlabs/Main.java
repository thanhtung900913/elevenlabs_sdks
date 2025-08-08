package org.thanhtung.elevenlabs;

public class Main {
    static class number{
        public static int a = 20;

    }
    public static void main(String[] args) {
        number n = new number();
        add(n);
        System.out.println(n.a);
    }
    public static void add(number n){
        number.a += 10;
    }
}