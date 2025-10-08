package com.exist.helpdesk_activity.repository;

import com.exist.helpdesk_activity.model.Remark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RemarkRepository extends JpaRepository<Remark, Long>{
    List<Remark> findByTicket_TicketId(Long ticketId);
}
