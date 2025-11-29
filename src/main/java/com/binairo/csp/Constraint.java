package com.binairo.csp;

import java.util.List;
import java.util.Map;

public interface Constraint {
    // Returns the list of variables involved in this constraint
    List<Variable> getScope();

    // Checks if the constraint is satisfied given the current assignment
    boolean isSatisfied(Map<Variable, Integer> assignment);
}
