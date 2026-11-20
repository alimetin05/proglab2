package model;

import java.util.List;

public class Frame {
    public String info;
    public List<RobotRecord> records;

    public Frame(String info, List<RobotRecord> records) {
        this.info = info;
        this.records = records;
    }
}
