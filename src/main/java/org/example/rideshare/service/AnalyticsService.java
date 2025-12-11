package org.example.rideshare.service;

import org.bson.Document;
import org.example.rideshare.model.Ride;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    private final MongoTemplate template;

    public AnalyticsService(MongoTemplate template) {
        this.template = template;
    }

    public Double totalEarnings(String driver) {
        MatchOperation match = match(Criteria.where("driverUsername").is(driver).and("status").is("COMPLETED"));
        GroupOperation group = group().sum("fare").as("total");
        Aggregation agg = newAggregation(match, group);

        Document result = template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();

        return result != null ? result.getDouble("total") : 0.0;
    }

    // API 10: Rides count grouped by date
    public List<Map> getRidesPerDay() {
        // Group by createdDate formatted usually calls for specific date operators,
        // but for simplicity with Java/Mongo assume simplified daily buckets or just
        // returning the aggregation per day
        // In real mongo, would use $dateToString

        Aggregation agg = newAggregation(
                project("createdDate")
                        .andExpression("dateToString('%Y-%m-%d', createdDate)").as("date"),
                group("date").count().as("count"),
                sort(Sort.Direction.ASC, "_id"));

        return template.aggregate(agg, "rides", Map.class).getMappedResults();
    }

    // API 11: Driver stats: rides, avg, total fare
    public Map<String, Object> getDriverSummary(String driverId) {
        Aggregation agg = newAggregation(
                match(Criteria.where("driverUsername").is(driverId)),
                group() // group all for this driver
                        .count().as("totalRides")
                        .sum("fare").as("totalFare")
                        .avg("distanceKm").as("avgDistance"));

        return template.aggregate(agg, "rides", Map.class).getUniqueMappedResult();
    }

    // API 12: Total spent + total completed rides for user
    public Map<String, Object> getUserSpending(String userId) {
        Aggregation agg = newAggregation(
                match(Criteria.where("passengerUsername").is(userId).and("status").is("COMPLETED")),
                group()
                        .count().as("completedRides")
                        .sum("fare").as("totalSpent"));
        return template.aggregate(agg, "rides", Map.class).getUniqueMappedResult();
    }

    // API 13: Count rides grouped by status
    public List<Map> getStatusSummary() {
        Aggregation agg = newAggregation(
                group("status").count().as("count"));
        return template.aggregate(agg, "rides", Map.class).getMappedResults();
    }
}
