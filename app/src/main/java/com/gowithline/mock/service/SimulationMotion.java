package com.gowithline.mock.service;

import com.gowithline.mock.geo.GeoMath;
import com.gowithline.mock.geo.PointD;
import com.gowithline.mock.geo.RoutePath;
import com.gowithline.mock.geo.RouteSimulator;

/** Worker-thread motion model. All timestamps use elapsed realtime in milliseconds. */
final class SimulationMotion {
    private final RouteSimulator route;
    private PointD joystickPosition;
    private double joystickBearing;
    private boolean joystickActive;
    private double joystickMeters;
    private double speedMps;
    private long lastElapsedMs;
    private boolean paused;

    SimulationMotion(RoutePath path, double speedMps, boolean loop, long now) {
        route = new RouteSimulator(path, speedMps, loop);
        this.speedMps = speedMps;
        lastElapsedMs = now;
    }

    SimulationMotion(PointD start, double speedMps, long now) {
        route = null;
        joystickPosition = start;
        this.speedMps = speedMps;
        lastElapsedMs = now;
    }

    // Settle the old speed and direction before changing either control.
    void advanceTo(long now) {
        if (now <= lastElapsedMs) {
            return;
        }
        long delta = now - lastElapsedMs;
        lastElapsedMs = now;
        if (paused) {
            return;
        }
        if (route != null) {
            route.advance(delta);
        } else if (joystickActive) {
            double distance = speedMps * (delta / 1000.0);
            joystickPosition = GeoMath.destinationPoint(joystickPosition, joystickBearing, distance);
            joystickMeters += distance;
        }
    }

    void setSpeedMps(double speedMps, long now) {
        advanceTo(now);
        this.speedMps = speedMps;
        if (route != null) {
            route.setSpeedMps(speedMps);
        }
    }

    void setJoystickDirection(double bearing, boolean active, long now) {
        if (route != null || paused) {
            return;
        }
        advanceTo(now);
        joystickBearing = GeoMath.normalizeBearing(bearing);
        joystickActive = active;
    }

    void pause(long now) {
        advanceTo(now);
        paused = true;
        joystickActive = false;
    }

    void resume(long now) {
        advanceTo(now);
        paused = false;
    }

    boolean isFinished() {
        return route != null && route.isFinished();
    }

    boolean isMoving() {
        return !paused && (route != null ? route.isRunning() : joystickActive);
    }

    RoutePath.Sample getSample() {
        return route != null ? route.getSample()
                : new RoutePath.Sample(joystickPosition, joystickBearing, 0);
    }

    double getTravelledMeters() {
        return route != null ? route.getTravelledMeters() : joystickMeters;
    }

    double getTotalMeters() {
        return route != null ? route.getTotalMeters() : 0.0;
    }

    double getProgress() {
        return route != null ? route.getProgress() : 0.0;
    }
}
