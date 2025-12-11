package org.example.rideshare.service;

import org.example.rideshare.model.Ride;
import org.example.rideshare.repository.RideRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class RideService {

    private final RideRepository repo;
    private final MongoTemplate template;

    public RideService(RideRepository repo, MongoTemplate template) {
        this.repo = repo;
        this.template = template;
    }

    public Ride createRide(String passenger, Ride ride) {
        ride.setPassengerUsername(passenger);
        ride.setStatus("REQUESTED");
        if (ride.getCreatedDate() == null) {
            ride.setCreatedDate(new Date());
        }
        return repo.save(ride);
    }

    @Transactional
    public Ride acceptRide(String id, String driver) {
        Ride r = repo.findById(id).orElseThrow();
        r.setDriverUsername(driver);
        r.setStatus("ACCEPTED");
        return repo.save(r);
    }

    public Ride completeRide(String id) {
        Ride r = repo.findById(id).orElseThrow();
        r.setStatus("COMPLETED");
        return repo.save(r);
    }

    // API 1: Search pickup OR drop by keyword
    public List<Ride> searchRides(String text) {
        Query query = new Query();
        query.addCriteria(new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")));
        return template.find(query, Ride.class);
    }

    // API 2: Filter rides by min–max distance
    public List<Ride> filterByDistance(Double min, Double max) {
        Query query = new Query();
        query.addCriteria(Criteria.where("distanceKm").gte(min).lte(max));
        return template.find(query, Ride.class);
    }

    // API 3: Get rides between two dates
    public List<Ride> filterByDateRange(LocalDate start, LocalDate end) {
        Date startDate = Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        Query query = new Query();
        query.addCriteria(Criteria.where("createdDate").gte(startDate).lt(endDate));
        return template.find(query, Ride.class);
    }

    // API 4: Sort rides by fare (asc/desc)
    public List<Ride> sortRides(String order) {
        Query query = new Query();
        query.with(Sort.by("asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC, "fare"));
        return template.find(query, Ride.class);
    }

    // API 5: All rides for a user
    public List<Ride> getRidesByUser(String userId) {
        Query query = new Query();
        // Assuming userId fits either passenger or driver, but prompt says
        // "user/{userId}", likely passenger.
        // Or checking both? "Simple equality filter" implies one field. Usually
        // passenger.
        query.addCriteria(Criteria.where("passengerUsername").is(userId));
        return template.find(query, Ride.class);
    }

    // API 6: Rides for user filtered by status
    public List<Ride> getRidesByUserAndStatus(String userId, String status) {
        Query query = new Query();
        query.addCriteria(Criteria.where("passengerUsername").is(userId).and("status").is(status));
        return template.find(query, Ride.class);
    }

    // API 7: Rides accepted by a driver (Active)
    public List<Ride> getDriverActiveRides(String driverId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("driverUsername").is(driverId).and("status").is("ACCEPTED"));
        return template.find(query, Ride.class);
    }

    // API 8: Status filter + keyword search combined
    public List<Ride> filterByStatusAndKeyword(String status, String keyword) {
        Query query = new Query();
        Criteria statusCriteria = Criteria.where("status").is(status);
        Criteria keywordCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(keyword, "i"),
                Criteria.where("dropLocation").regex(keyword, "i"));
        query.addCriteria(new Criteria().andOperator(statusCriteria, keywordCriteria));
        return template.find(query, Ride.class);
    }

    // API 9: Advanced search (Keyword + status + sort + pagination)
    public Page<Ride> advancedSearch(String search, String status, String sort, String order, int page, int size) {
        Query query = new Query();

        if (search != null && !search.isEmpty()) {
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(search, "i"),
                    Criteria.where("dropLocation").regex(search, "i")));
        }

        if (status != null && !status.isEmpty()) {
            query.addCriteria(Criteria.where("status").is(status));
        }

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC,
                        sort != null ? sort : "createdDate"));

        query.with(pageable);

        List<Ride> list = template.find(query, Ride.class);
        long count = template.count(query.skip(-1).limit(-1), Ride.class); // count ignore skip/limit

        return new org.springframework.data.domain.PageImpl<>(list, pageable, count);
    }

    // API 14: Rides on a specific date
    public List<Ride> getRidesByDate(LocalDate date) {
        Date start = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        Query query = new Query();
        query.addCriteria(Criteria.where("createdDate").gte(start).lt(end));
        return template.find(query, Ride.class);
    }
}
