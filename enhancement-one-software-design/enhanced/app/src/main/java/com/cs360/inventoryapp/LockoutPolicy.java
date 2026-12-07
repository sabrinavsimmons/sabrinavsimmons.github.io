package com.cs360.inventoryapp;

// Rules for locking a username after repeated failed logins. Kept separate
// from the database code so the rules can be unit tested on their own.
public final class LockoutPolicy {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long LOCKOUT_MILLIS = 5 * 60 * 1000L;

    // The saved failure count and lock time for one username
    public static final class Attempts {
        public final int failedCount;
        public final long lockedUntil;

        public Attempts(int failedCount, long lockedUntil) {
            this.failedCount = failedCount;
            this.lockedUntil = lockedUntil;
        }
    }

    public static final Attempts NONE = new Attempts(0, 0);

    private LockoutPolicy() {
        // Utility class; not meant to be instantiated
    }

    // A username stays locked until its lock time has passed
    public static boolean isLocked(Attempts attempts, long now) {
        return now < attempts.lockedUntil;
    }

    // Records one more failure. The fifth failure in a row starts a lock and
    // resets the count, so the user gets five fresh tries once the lock ends.
    public static Attempts afterFailure(Attempts attempts, long now) {
        int count = attempts.failedCount + 1;
        if (count >= MAX_FAILED_ATTEMPTS) {
            return new Attempts(0, now + LOCKOUT_MILLIS);
        }
        return new Attempts(count, 0);
    }
}