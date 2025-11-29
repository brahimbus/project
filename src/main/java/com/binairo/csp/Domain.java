package com.binairo.csp;

import java.util.ArrayList;
import java.util.List;

public class Domain {
    private List<Integer> values;

    public Domain(List<Integer> initialValues) {
        this.values = new ArrayList<>(initialValues);
    }

    public Domain(Domain other) {
        this.values = new ArrayList<>(other.values);
    }

    public List<Integer> getValues() {
        return values;
    }

    public boolean contains(int value) {
        return values.contains(value);
    }

    public void remove(int value) {
        values.remove(Integer.valueOf(value)); // Remove object, not index
    }

    public void add(int value) {
        if (!values.contains(value)) {
            values.add(value);
        }
    }

    public int size() {
        return values.size();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }
    
    @Override
    public String toString() {
        return values.toString();
    }
}
