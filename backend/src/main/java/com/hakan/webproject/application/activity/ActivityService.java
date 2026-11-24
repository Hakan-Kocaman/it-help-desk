package com.hakan.webproject.application.activity;

import com.hakan.webproject.domain.mapper.Mappers;
import com.hakan.webproject.domain.transfer.ActivityTransfer;
import com.hakan.webproject.repository.SatisfactionRatingRepo;
import com.hakan.webproject.repository.TicketRepo;
import com.hakan.webproject.repository.TicketStatusHistoryRepo;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.mapper.Mapper;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Transactional
@Service
@RequiredArgsConstructor
public class ActivityService {
    private final TicketRepo _ticketRepo;
    private final SatisfactionRatingRepo _satisfactionRatingRepo;
    private final TicketStatusHistoryRepo _ticketStatusHistoryRepo;

    public ActivityTransfer GetActivity(UUID accountId){
        var totalTickets = _ticketRepo.countTicketByAssignedToId(accountId);
        var averageRating = _satisfactionRatingRepo.findAverageScoreByAssignedToId(accountId);
        var lastStatusChanges = _ticketStatusHistoryRepo.findTop10ByChangedByIdOrderByCreatedAtDesc(accountId);
        var lastStatusChangesTransfer = Mappers.MapTicketHistoryListToTransfer(lastStatusChanges);
        return new ActivityTransfer(totalTickets,averageRating,lastStatusChangesTransfer);
    }
}
