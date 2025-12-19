package za.gov.dedect.workflow.dao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import za.gov.dedect.workflow.domain.Activity;

import java.util.List;

public interface ActivityRepository extends PagingAndSortingRepository<Activity, Long> {
    @Query("select act from Activity act where act.processInstance.businessKey = ?1 order by act.createdDate desc")
    List<Activity> findActivityByBusinessKey(String businessKey,Pageable pageable);
}
