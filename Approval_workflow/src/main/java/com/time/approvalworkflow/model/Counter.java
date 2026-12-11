package com.time.approvalworkflow.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


/**
 * Last request number used for one year, e.g. _id = requestNo-2026. Incremented atomically.
 */
@Document(collection = "counters")
public class Counter {

    @Id
    private String id;

    private long seq;

    public Counter() {
    }

    public Counter(String id, long seq) {
        this.id = id;
        this.seq = seq;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getSeq() {
        return seq;
    }

    public void setSeq(long seq) {
        this.seq = seq;
    }
}
