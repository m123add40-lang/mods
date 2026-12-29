package vn.donutbuilder.placement;

import java.util.List;
import java.util.Objects;

/**
 * Safe, tick-driven orchestration for an automatic build session.
 * This controller does not discover server permission and does not implement Minecraft clicks;
 * callers must supply an explicit permission decision and a version-specific executor.
 */
public final class AutoBuildController {
    public enum State { DISABLED, WAITING, RUNNING, PAUSED, BLOCKED, COMPLETE, STOPPED }

    private final PlacementExecutor executor;
    private final BuildSession session;
    private List<PlacementPlanner.PlannedBlock> queue = List.of();
    private int cursor;
    private int tickCredit;
    private State state = State.DISABLED;
    private String reason = "Not configured";

    public AutoBuildController(PlacementExecutor executor, BuildSession session) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.session = Objects.requireNonNull(session, "session");
    }

    public void loadPlan(List<PlacementPlanner.PlannedBlock> plan, int blockedTargets) {
        queue = plan == null ? List.of() : List.copyOf(plan);
        cursor = 0;
        tickCredit = 0;
        session.loadPlan(queue, blockedTargets);
        state = queue.isEmpty() ? (blockedTargets > 0 ? State.BLOCKED : State.COMPLETE) : State.WAITING;
        reason = blockedTargets > 0 ? "Missing materials or unresolved targets" : "Plan ready";
        executor.stop();
    }

    /** Arm is an explicit user action; server permission must be separately confirmed. */
    public void arm(boolean enabled, boolean serverPermissionConfirmed) {
        session.setArmed(enabled && serverPermissionConfirmed);
        if (!enabled) {
            session.setArmed(false);
            executor.stop();
            state = queue.isEmpty() ? State.DISABLED : State.WAITING;
            reason = "Disarmed by user";
        } else if (!serverPermissionConfirmed) {
            session.setArmed(false);
            state = State.BLOCKED;
            reason = "Server permission has not been confirmed";
            executor.stop();
        } else if (!queue.isEmpty()) {
            session.setArmed(true);
            state = State.WAITING;
            reason = "Armed; waiting for safe conditions";
        }
    }

    /** Call once per client tick (20 ticks/second). */
    public void tick(PlacementPolicy policy, boolean playerPresent, boolean worldPresent,
                     boolean screenOpen) {
        Objects.requireNonNull(policy, "policy");
        if (state == State.STOPPED || state == State.COMPLETE || state == State.BLOCKED) return;
        if (!policy.mayRun(playerPresent, worldPresent, screenOpen, session.armed())) {
            executor.stop();
            state = State.PAUSED;
            reason = "Paused: permission, player, world, screen or arm condition not met";
            return;
        }
        if (cursor >= queue.size()) {
            finish();
            return;
        }
        int rate = policy.configuredPlacementsPerSecond();
        tickCredit = Math.min(20, tickCredit + rate);
        if (tickCredit < 20) {
            state = State.RUNNING;
            return;
        }
        tickCredit -= 20;
        PlacementExecutor.Result result = executor.tryPlace(queue.get(cursor));
        switch (result) {
            case PLACED_OR_ACCEPTED -> {
                cursor++;
                session.markCompleted();
                state = cursor >= queue.size() ? State.COMPLETE : State.RUNNING;
                reason = cursor >= queue.size() ? "Plan complete" : "Building";
                if (cursor >= queue.size()) executor.stop();
            }
            case RETRYABLE -> { state = State.PAUSED; reason = "Waiting to retry current target"; }
            case REJECTED -> { state = State.BLOCKED; reason = "Server rejected placement; stopped"; executor.stop(); }
            case INVALID_TARGET -> { state = State.BLOCKED; reason = "Invalid target; stopped"; executor.stop(); }
            case PAUSED -> { state = State.PAUSED; reason = "Executor paused"; }
        }
    }

    public void stop(String why) {
        executor.stop();
        session.setArmed(false);
        state = State.STOPPED;
        reason = why == null ? "Stopped" : why;
    }

    private void finish() {
        executor.stop();
        state = State.COMPLETE;
        reason = "Plan complete";
    }

    public State state() { return state; }
    public String reason() { return reason; }
    public int remaining() { return Math.max(0, queue.size() - cursor); }
    public int completedFromQueue() { return cursor; }
}
