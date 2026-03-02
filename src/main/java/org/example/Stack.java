package org.example;

public class Stack {
    private long[] stack;
    private int size;

    public Stack(int capacity) {
        stack = new long[capacity];
        size = 0;
    }

    public void push(long value) {
        stack[size++] = value;
    }

    public long pop() {
        return stack[--size];
    }
    public int getSize(){
        return size;
    }
}
