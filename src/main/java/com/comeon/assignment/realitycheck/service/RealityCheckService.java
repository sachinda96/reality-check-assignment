package com.comeon.assignment.realitycheck.service;

import com.comeon.assignment.realitycheck.exception.RealityCheckException;
import com.comeon.assignment.realitycheck.model.PlayerRecord;
import com.comeon.assignment.realitycheck.model.RealityCheckSession;
import com.comeon.assignment.realitycheck.repository.RealityCheckRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class RealityCheckService {
    private static final String ACTIVE = "ACTIVE";

    private final RealityCheckRepository repository;

    public String getStatus(long playerId) throws RealityCheckException {
        RealityCheckSession session = repository.findByPlayerAndStatus(playerId, ACTIVE)
                .orElseThrow(() -> new RealityCheckException("NO_ACTIVE_CHECK"));

        return session.getStatus();
    }

    public PlayerRecord findPlayer(long playerId) {
        return repository.findPlayerFull(playerId);
    }

    public RealityCheckSession createActiveSession(long playerId, long franchiseId, int intervalMinutes) {
        long now = Instant.now().getEpochSecond();
        RealityCheckSession session = new RealityCheckSession();
        session.setPlayerId(playerId);
        session.setFranchiseId(franchiseId);
        session.setStatus(ACTIVE);
        session.setIntervalMinutes(intervalMinutes);
        session.setStartedAt(now);
        session.setLastPromptAt(now);
        session.setElapsedSeconds(0);
        session.setNetAmountMinor(0);
        session.setAcknowledged(false);
        session.setNextCheckAt(now + (long) intervalMinutes * 60);
        repository.insertSession(session);
        return repository.findByPlayerAndStatus(playerId, ACTIVE).orElse(session);
    }

    public RealityCheckSession getOrCreateActiveSession(long playerId, long franchiseId, int intervalMinutes) {
        return repository.findByPlayerAndStatus(playerId, ACTIVE)
                .orElseGet(() -> createActiveSession(playerId, franchiseId, intervalMinutes));
    }

    public RealityCheckSession updateSession(long playerId, int intervalMinutes) throws RealityCheckException {
        RealityCheckSession session = repository.findByPlayerAndStatus(playerId, ACTIVE)
                .orElseThrow(() -> new RealityCheckException("NO_ACTIVE_CHECK"));

        applyIntervalUpdate(session, intervalMinutes);
        repository.updateSession(session);
        return session;
    }

    public RealityCheckSession acknowledge(long playerId) throws RealityCheckException {
        RealityCheckSession session = repository.findByPlayerAndStatus(playerId, ACTIVE)
                .orElseThrow(() -> new RealityCheckException("NO_ACTIVE_CHECK"));

        session.setAcknowledged(true);
        session.setAcknowledgedAt(Instant.now());
        repository.updateSession(session);
        return session;
    }

    public List<Long> activePlayerIds() {
        return repository.findActivePlayerIds();
    }

    public Optional<RealityCheckSession> refresh(long playerId) {
        Optional<RealityCheckSession> maybeSession = repository.findByPlayerAndStatus(playerId, ACTIVE);
        if (maybeSession.isEmpty()) {
            return Optional.empty();
        }

        RealityCheckSession session = maybeSession.get();
        long now = Instant.now().getEpochSecond();
        session.setElapsedSeconds(now - session.getStartedAt());

        boolean promptDue = now >= session.getNextCheckAt();
        if (promptDue) {
            session.setAcknowledged(false);
            session.setLastPromptAt(now);
            session.setNextCheckAt(now + (long) session.getIntervalMinutes() * 60);
            repository.updateSession(session);
        }

        return promptDue ? Optional.of(session) : Optional.empty();
    }

    public RealityCheckSession getActiveSession(long playerId) {
        return repository.findByPlayerAndStatus(playerId, ACTIVE).orElse(null);
    }

    private void applyIntervalUpdate(RealityCheckSession session, int intervalMinutes) {
        long now = Instant.now().getEpochSecond();
        session.setElapsedSeconds(now - session.getStartedAt());
        session.setIntervalMinutes(intervalMinutes);
        if (now >= session.getNextCheckAt()) {
            session.setAcknowledged(false);
            session.setLastPromptAt(now);
            session.setNextCheckAt(now + (long) intervalMinutes * 60);
        }
    }
}
