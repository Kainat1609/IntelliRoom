package com.intelliroom.app.ui.gesture;

public class GestureMapper {

    public static class Command {
        public final String device;
        public final String action;
        public final String description;

        public Command(String device, String action, String description) {
            this.device = device;
            this.action = action;
            this.description = description;
        }
    }

    public static Command map(GestureClassifier.GestureType gesture) {
        switch (gesture) {
            case FAN_TOGGLE:
                return new Command("FAN", "TOGGLE", "1 finger (index) -> Toggle Fan");
            case LIGHT_TOGGLE:
                return new Command("LIGHT", "TOGGLE", "2 fingers -> Toggle Light");
            case AC_TOGGLE:
                return new Command("AC", "TOGGLE", "3 fingers -> Toggle AC");
            case HEATER_TOGGLE:
                return new Command("HEATER", "TOGGLE", "4 fingers -> Toggle Heater");
            case MODE_AUTO:
                return new Command("MODE", "AUTO", "Thumbs Up -> Switch to Auto mode");
            case MODE_MANUAL:
                return new Command("MODE", "MANUAL", "Closed Fist -> Switch to Manual mode");
            default:
                return null;
        }
    }
}
