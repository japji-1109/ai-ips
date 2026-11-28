package com.aiips.service;

import com.aiips.dto.FeedbackDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.exception.ForbiddenException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.repository.FeedbackRepository;
import com.aiips.repository.InterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for retrieving AI-generated interview feedback.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final InterviewSessionRepository sessionRepository;

    public FeedbackDto getFeedback(String feedbackId, String requesterUid, boolean isAdmin) {
        FeedbackDto feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with ID: " + feedbackId));
        verifyAccess(feedback.getUserId(), requesterUid, isAdmin);
        return feedback;
    }

    public FeedbackDto getFeedbackByAnswer(String answerId, String requesterUid, boolean isAdmin) {
        FeedbackDto feedback = feedbackRepository.findByAnswerId(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for answer ID: " + answerId));
        verifyAccess(feedback.getUserId(), requesterUid, isAdmin);
        return feedback;
    }

    public List<FeedbackDto> getFeedbackBySession(String sessionId, String requesterUid, boolean isAdmin) {
        InterviewSessionDto session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with ID: " + sessionId));
        verifyAccess(session.getUserId(), requesterUid, isAdmin);
        return feedbackRepository.findBySessionId(sessionId);
    }

    public List<FeedbackDto> getFeedbackByUser(String userId) {
        return feedbackRepository.findByUserId(userId);
    }

    private void verifyAccess(String ownerUid, String requesterUid, boolean isAdmin) {
        if (!isAdmin && !ownerUid.equals(requesterUid)) {
            throw new ForbiddenException("You do not have permission to access this feedback");
        }
    }
}
