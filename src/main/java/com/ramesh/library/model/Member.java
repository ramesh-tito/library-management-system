package com.ramesh.library.model;

/** A registered library member. */
public class Member {
    private final int id;
    private final String name;

    public Member(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    public String toRecord() { return id + "|" + name; }

    public static Member fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        return new Member(Integer.parseInt(p[0]), p[1]);
    }

    @Override
    public String toString() { return String.format("[%d] %s", id, name); }
}
