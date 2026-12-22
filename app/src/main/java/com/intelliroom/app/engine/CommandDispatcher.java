package com.intelliroom.app.engine;

public interface CommandDispatcher {
    enum ResultValue { EXECUTED, BLOCKED, NOT_UNDERSTOOD, FAILED }

    class DispatchResult {
        public final ResultValue result;
        public final String message;
        public final boolean simulated;

        public DispatchResult(ResultValue result, String message, boolean simulated) {
            this.result = result;
            this.message = message;
            this.simulated = simulated;
        }
    }

    DispatchResult dispatch(String device, String action, String source);
}
