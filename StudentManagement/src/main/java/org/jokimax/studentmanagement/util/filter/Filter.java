package org.jokimax.studentmanagement.util.filter;

public abstract class Filter {
    protected int minId;
    protected int maxId;

    Filter(int minId, int maxId) {
        this.minId = minId;
        this.maxId = maxId;
    }

    public int getMinId() {
        return minId;
    }

    public int getMaxId() {
        return maxId;
    }
}
