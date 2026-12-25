package com.gowithline.mock.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.gowithline.mock.service.ServiceDiagnostics;

import org.junit.Test;

public class DiagnosticsDialogTest {
    private final ServiceDiagnostics running = new ServiceDiagnostics(
            true, true, false, false, null, null, null,
            12, null, 4, 31.23456, 121.56789, 31.23456, 121.56789, 1000, null);

    @Test
    public void firstProviderFailureIsDifferentFromIdle() {
        ServiceDiagnostics failed = new ServiceDiagnostics(
                false, false, false, false, "GPS error", "network error", "fused error",
                0, null, 0, Double.NaN, Double.NaN, Double.NaN, Double.NaN, 0, "无法创建模拟位置");
        String text = DiagnosticsDialog.buildServiceText(failed, 1000, false);
        assertTrue(text.contains("启动失败"));
        assertTrue(text.contains("GPS error"));
        assertTrue(text.contains("network error"));
        assertTrue(text.contains("fused error"));
        assertFalse(text.contains("未启动模拟"));
        assertTrue(DiagnosticsDialog.buildServiceText(ServiceDiagnostics.idle(), 1000, false)
                .contains("未启动模拟"));
    }

    @Test
    public void echoExpiresAfterFiveSeconds() {
        assertFalse(ServiceDiagnostics.idle().hasRecentEcho(1000));
        assertTrue(running.hasRecentEcho(5999));
        assertFalse(running.hasRecentEcho(6000));
        assertFalse(DiagnosticsDialog.buildServiceText(running, 5999, false).contains("回读中断"));
        assertTrue(DiagnosticsDialog.buildServiceText(running, 6000, false).contains("回读中断"));
    }

    @Test
    public void coordinatesAreOptionalAndCountsAndAgeArePreserved() {
        String text = DiagnosticsDialog.buildServiceText(running, 3000, false);
        assertFalse(text.contains("31.23456"));
        assertFalse(text.contains("121.56789"));
        assertTrue(text.contains("已注入：12 次"));
        assertTrue(text.contains("成功 4 次"));
        assertTrue(text.contains("2 秒前"));
        assertTrue(DiagnosticsDialog.buildServiceText(running, 3000, true)
                .contains("31.23456, 121.56789"));
    }
}
