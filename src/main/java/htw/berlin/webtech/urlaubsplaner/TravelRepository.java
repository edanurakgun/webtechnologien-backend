package htw.berlin.webtech.urlaubsplaner;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

public interface TravelRepository extends CrudRepository<Travelling, Long> {
}
