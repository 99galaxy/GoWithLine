package com.gowithline.mock.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.gowithline.mock.geo.GeoMath;
import com.gowithline.mock.geo.PointD;
import com.gowithline.mock.geo.RoutePath;

import org.junit.Test;

import java.util.Arrays;

public class SimulationMotionTest {
    private final PointD origin = new PointD(0, 0);
    private final RoutePath route = new RoutePath(Arrays.asList(origin, new PointD(0, 0.001)));

    @Test
    public void speedChangeSplitsTickAtEventTime() {
        SimulationMotion motion = new SimulationMotion(route, 10, false, 1000);
        motion.setSpeedMps(20, 1150);
        motion.advanceTo(1200);
        assertEquals(2.5, motion.getTravelledMeters(), 1e-9);
    }

    @Test
    public void pauseSettlesDistanceAndSkipsPausedTimeIncludingSpeedChanges() {
        SimulationMotion motion = new SimulationMotion(route, 10, false, 0);
        motion.pause(150);
        assertFalse(motion.isMoving());
        motion.setSpeedMps(20, 3000);
        motion.advanceTo(4000);
        assertEquals(1.5, motion.getTravelledMeters(), 1e-9);
        motion.resume(5000);
        motion.advanceTo(5100);
        assertEquals(3.5, motion.getTravelledMeters(), 1e-9);
    }

    @Test
    public void pauseAtFinishDoesNotRestartRoute() {
        SimulationMotion motion = new SimulationMotion(route, 10, false, 0);
        motion.pause(12000);
        assertTrue(motion.isFinished());
        assertFalse(motion.isMoving());
        assertEquals(1.0, motion.getProgress(), 0);
    }

    @Test
    public void joystickTapTurnAndReleaseBetweenTicks() {
        SimulationMotion motion = new SimulationMotion(origin, 10, 0);
        motion.setJoystickDirection(90, true, 20);
        motion.setJoystickDirection(0, true, 70);
        motion.setSpeedMps(20, 120);
        motion.setJoystickDirection(0, false, 170);
        motion.advanceTo(200);
        PointD east = GeoMath.destinationPoint(origin, 90, 0.5);
        PointD expected = GeoMath.destinationPoint(east, 0, 1.5);
        assertEquals(0, GeoMath.distanceMeters(expected, motion.getSample().point), 1e-6);
        assertEquals(2.0, motion.getTravelledMeters(), 1e-9);
        assertFalse(motion.isMoving());
    }

    @Test
    public void joystickResumeWaitsForNewInput() {
        SimulationMotion motion = new SimulationMotion(origin, 10, 0);
        motion.setJoystickDirection(90, true, 0);
        motion.pause(100);
        motion.setJoystickDirection(0, true, 500);
        motion.resume(1000);
        motion.advanceTo(1200);
        assertEquals(1.0, motion.getTravelledMeters(), 1e-9);
        assertFalse(motion.isMoving());
    }
}
