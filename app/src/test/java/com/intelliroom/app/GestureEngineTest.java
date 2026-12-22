package com.intelliroom.app;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.intelliroom.app.data.DeviceStateStore;
import com.intelliroom.app.engine.CommandDispatcher;
import com.intelliroom.app.engine.DecisionEngineStub;
import com.intelliroom.app.ui.gesture.GestureClassifier;
import com.intelliroom.app.ui.gesture.GestureMapper;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class GestureEngineTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private DecisionEngineStub engine;
    private DeviceStateStore store;

    @Before
    public void setUp() {
        engine = new DecisionEngineStub();
        store = DeviceStateStore.getInstance();
        store.setAutoMode(false);
        store.setAcOn(false);
        store.setHeaterOn(false);
        store.setFanOn(false);
        store.setLightOn(false);
    }

    @Test
    public void testManualModeDeviceToggle() {
        CommandDispatcher.DispatchResult res = engine.dispatch("FAN", "TOGGLE", "GESTURE");
        Assert.assertEquals(CommandDispatcher.ResultValue.EXECUTED, res.result);
        Assert.assertTrue(store.isFanOn());
    }

    @Test
    public void testAutoModeBlocksDeviceGesture() {
        store.setAutoMode(true);
        CommandDispatcher.DispatchResult res = engine.dispatch("FAN", "TOGGLE", "GESTURE");
        Assert.assertEquals(CommandDispatcher.ResultValue.BLOCKED, res.result);
        Assert.assertFalse(store.isFanOn());
    }

    @Test
    public void testAcHeaterInterlock() {
        store.setAcOn(true);
        CommandDispatcher.DispatchResult res = engine.dispatch("HEATER", "TOGGLE", "GESTURE");
        Assert.assertEquals(CommandDispatcher.ResultValue.BLOCKED, res.result);
        Assert.assertFalse(store.isHeaterOn());
    }

    @Test
    public void testGestureMapperMapping() {
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.FAN_TOGGLE));
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.LIGHT_TOGGLE));
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.AC_TOGGLE));
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.HEATER_TOGGLE));
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.MODE_AUTO));
        Assert.assertNotNull(GestureMapper.map(GestureClassifier.GestureType.MODE_MANUAL));
        Assert.assertNull(GestureMapper.map(GestureClassifier.GestureType.UNKNOWN));
    }
}
