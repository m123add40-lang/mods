package vn.donutbuilder.placement;

import java.util.List;

/** Session state shared by HUD and GUI; distinguishes ready work from blocked work. */
public final class BuildSession {
    private String status = "Waiting for Litematica placement";
    private int completed;
    private int total;
    private int blocked;
    private boolean armed;

    public void loadPlan(List<PlacementPlanner.PlannedBlock> plan) {
        loadPlan(plan, 0);
    }

    public void loadPlan(List<PlacementPlanner.PlannedBlock> plan, int blockedTargets) {
        total = plan == null ? 0 : plan.size() + Math.max(0, blockedTargets);
        blocked = Math.max(0, blockedTargets);
        completed = 0;
        armed = false;
        status = total == 0 ? "No build targets"
                : blocked > 0 ? "Plan has missing materials" : "Plan ready";
    }

    public void markCompleted() {
        if (completed < total - blocked) completed++;
        status = completed >= total - blocked && blocked == 0 ? "Plan complete" : "Building";
    }

    public void setStatus(String status) { this.status = status == null ? "Unknown" : status; }
    public void setArmed(boolean armed) { this.armed = armed; }
    public String status() { return status; }
    public int completed() { return completed; }
    public int total() { return total; }
    public int blocked() { return blocked; }
    public boolean armed() { return armed; }
    public int percent() { return total == 0 ? 0 : completed * 100 / total; }
}
