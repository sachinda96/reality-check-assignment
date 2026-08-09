package com.comeon.assignment.realitycheck.repository;

import com.comeon.assignment.realitycheck.model.PlayerRecord;
import com.comeon.assignment.realitycheck.model.RealityCheckSession;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.Handle;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RealityCheckRepository {

    private final Jdbi jdbi;

    public Optional<RealityCheckSession> findByPlayerAndStatus(long playerId, String status) {
        try (Handle handle = jdbi.open()) {
            return handle.createQuery("SELECT * FROM reality_check_session WHERE player_id = :playerId AND status = :status")
                    .bind("playerId", playerId)
                    .bind("status", status)
                    .map((rs, ctx) -> mapSession(rs))
                    .findOne();
        }
    }

    public List<Long> findActivePlayerIds() {
        try (Handle handle = jdbi.open()) {
            return handle.createQuery("SELECT player_id FROM reality_check_session WHERE status = 'ACTIVE'")
                    .mapTo(Long.class)
                    .list();
        }
    }

    public void insertSession(RealityCheckSession session) {
        try (Handle handle = jdbi.open()) {
            handle.createUpdate("INSERT INTO reality_check_session " +
                            "(player_id, franchise_id, status, interval_minutes, started_at, last_prompt_at, " +
                            " elapsed_seconds, net_amount_minor, acknowledged, acknowledged_at, next_check_at) " +
                            "VALUES (:playerId, :franchiseId, :status, :intervalMinutes, :startedAt, :lastPromptAt, " +
                            " :elapsedSeconds, :netAmountMinor, :acknowledged, :acknowledgedAt, :nextCheckAt)")
                    .bind("playerId", session.getPlayerId())
                    .bind("franchiseId", session.getFranchiseId())
                    .bind("status", session.getStatus())
                    .bind("intervalMinutes", session.getIntervalMinutes())
                    .bind("startedAt", session.getStartedAt())
                    .bind("lastPromptAt", session.getLastPromptAt())
                    .bind("elapsedSeconds", session.getElapsedSeconds())
                    .bind("netAmountMinor", session.getNetAmountMinor())
                    .bind("acknowledged", session.isAcknowledged())
                    .bind("acknowledgedAt", session.getAcknowledgedAt() == null ? null : Timestamp.from(session.getAcknowledgedAt()))
                    .bind("nextCheckAt", session.getNextCheckAt())
                    .execute();
        }
    }

    public void updateSession(RealityCheckSession session) {
        try (Handle handle = jdbi.open()) {
            handle.createUpdate("UPDATE reality_check_session SET status = :status, interval_minutes = :intervalMinutes, " +
                            "last_prompt_at = :lastPromptAt, elapsed_seconds = :elapsedSeconds, " +
                            "net_amount_minor = :netAmountMinor, acknowledged = :acknowledged, acknowledged_at = :acknowledgedAt, next_check_at = :nextCheckAt " +
                            "WHERE id = :id")
                    .bind("status", session.getStatus())
                    .bind("intervalMinutes", session.getIntervalMinutes())
                    .bind("lastPromptAt", session.getLastPromptAt())
                    .bind("elapsedSeconds", session.getElapsedSeconds())
                    .bind("netAmountMinor", session.getNetAmountMinor())
                    .bind("acknowledged", session.isAcknowledged())
                    .bind("acknowledgedAt", session.getAcknowledgedAt() == null ? null : Timestamp.from(session.getAcknowledgedAt()))
                    .bind("nextCheckAt", session.getNextCheckAt())
                    .bind("id", session.getId())
                    .execute();
        }
    }

    public PlayerRecord findPlayerFull(long playerId) {
        try (Handle handle = jdbi.open()) {
            return handle.createQuery("SELECT * FROM player WHERE id = :playerId")
                    .bind("playerId", playerId)
                    .map((rs, ctx) -> mapPlayer(rs))
                    .findOne()
                    .orElse(null);
        }
    }

    private RealityCheckSession mapSession(org.jdbi.v3.core.statement.StatementContext rs) {
        throw new UnsupportedOperationException("Use mapSession with ResultSet");
    }

    private RealityCheckSession mapSession(java.sql.ResultSet rs) throws java.sql.SQLException {
        RealityCheckSession session = new RealityCheckSession();
        session.setId(rs.getLong("id"));
        session.setPlayerId(rs.getLong("player_id"));
        session.setFranchiseId(rs.getLong("franchise_id"));
        session.setStatus(rs.getString("status"));
        session.setIntervalMinutes(rs.getInt("interval_minutes"));
        session.setStartedAt(rs.getLong("started_at"));
        session.setLastPromptAt(rs.getLong("last_prompt_at"));
        session.setElapsedSeconds(rs.getLong("elapsed_seconds"));
        session.setNetAmountMinor(rs.getLong("net_amount_minor"));
        session.setAcknowledged(rs.getBoolean("acknowledged"));
        java.sql.Timestamp acknowledgedAtTimestamp = rs.getTimestamp("acknowledged_at");
        session.setAcknowledgedAt(acknowledgedAtTimestamp == null ? null : acknowledgedAtTimestamp.toInstant());
        session.setNextCheckAt(rs.getLong("next_check_at"));
        return session;
    }

    private PlayerRecord mapPlayer(java.sql.ResultSet rs) throws java.sql.SQLException {
        PlayerRecord player = new PlayerRecord();
        player.id = rs.getLong("id");
        player.franchiseId = rs.getLong("franchise_id");
        player.username = rs.getString("username");
        player.email = rs.getString("email");
        player.firstName = rs.getString("first_name");
        player.lastName = rs.getString("last_name");
        player.gender = rs.getString("gender");
        player.birthDate = rs.getDate("birth_date") == null ? null : rs.getDate("birth_date").toLocalDate();
        player.country = rs.getString("country");
        player.city = rs.getString("city");
        player.address = rs.getString("address");
        player.postalCode = rs.getString("postal_code");
        player.phone = rs.getString("phone");
        player.currency = rs.getString("currency");
        player.language = rs.getString("language");
        player.timezone = rs.getString("timezone");
        player.registeredAt = rs.getString("registered_at");
        player.lastLoginAt = rs.getString("last_login_at");
        player.kycStatus = rs.getString("kyc_status");
        player.vipLevel = rs.getInt("vip_level");
        player.marketingOptIn = rs.getBoolean("marketing_opt_in");
        player.selfExcluded = rs.getBoolean("self_excluded");
        player.depositLimitMinor = rs.getLong("deposit_limit_minor");
        player.balanceMinor = rs.getLong("balance_minor");
        player.bonusBalanceMinor = rs.getLong("bonus_balance_minor");
        player.loyaltyPoints = rs.getLong("loyalty_points");
        player.affiliateId = rs.getString("affiliate_id");
        player.referralCode = rs.getString("referral_code");
        player.riskScore = rs.getInt("risk_score");
        player.accountStatus = rs.getString("account_status");
        player.createdAt = rs.getString("created_at");
        player.updatedAt = rs.getString("updated_at");
        return player;
    }
}
