package com.servicehub.servicehub_api.service;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.exception.BusinessConflictException;
import com.servicehub.servicehub_api.exception.ForbiddenException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.*;
import com.servicehub.servicehub_api.repository.ReviewRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.util.InputSanitizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional
public class ReviewService {
    private final ReviewRepository reviews; private final ServiceRequestRepository requests; private final CurrentUserService current;
    public ReviewService(ReviewRepository reviews, ServiceRequestRepository requests, CurrentUserService current) { this.reviews = reviews; this.requests = requests; this.current = current; }

    public ReviewResponse create(Long requestId, ReviewRequest dto) {
        UserAccount user = current.get();
        ServiceRequest request = requests.findById(requestId).orElseThrow(() -> new ResourceNotFoundException("Solicitação não encontrada: " + requestId));
        if (!request.getClient().getId().equals(user.getId())) throw new ForbiddenException("Apenas o cliente da solicitação pode avaliar");
        if (request.getStatus() != ServiceRequestStatus.COMPLETED) throw new BusinessConflictException("A solicitação precisa estar concluída para receber avaliação");
        if (reviews.existsByRequestId(request.getId())) throw new BusinessConflictException("Esta solicitação já foi avaliada");
        return ReviewResponse.from(reviews.save(new Review(request, user, dto.rating(), InputSanitizer.html(dto.comment()))));
    }

    @Transactional(readOnly = true)
    public ReviewResponse getById(Long id) {
        return ReviewResponse.from(reviews.findById(id).orElseThrow(() -> new ResourceNotFoundException("Avaliação não encontrada: " + id)));
    }
}
