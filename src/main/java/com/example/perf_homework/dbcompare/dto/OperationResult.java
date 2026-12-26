package com.example.perf_homework.dbcompare.dto;

public class OperationResult {

    private String operation;
    private double jpaLatencyMs;
    private double mongoLatencyMs;
    private double jpaThroughputOpsSec;
    private double mongoThroughputOpsSec;
    private String details;

    public OperationResult() {
    }

    public OperationResult(String operation, double jpaLatencyMs, double mongoLatencyMs,
                           double jpaThroughputOpsSec, double mongoThroughputOpsSec, String details) {
        this.operation = operation;
        this.jpaLatencyMs = jpaLatencyMs;
        this.mongoLatencyMs = mongoLatencyMs;
        this.jpaThroughputOpsSec = jpaThroughputOpsSec;
        this.mongoThroughputOpsSec = mongoThroughputOpsSec;
        this.details = details;
    }

    public String getOperation() { return operation; }
    public double getJpaLatencyMs() { return jpaLatencyMs; }
    public double getMongoLatencyMs() { return mongoLatencyMs; }
    public double getJpaThroughputOpsSec() { return jpaThroughputOpsSec; }
    public double getMongoThroughputOpsSec() { return mongoThroughputOpsSec; }
    public String getDetails() { return details; }
}