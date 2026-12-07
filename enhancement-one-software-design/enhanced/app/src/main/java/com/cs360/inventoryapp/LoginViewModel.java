package com.cs360.inventoryapp;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Holds the login screen's logic and background work. The activity only
// displays the current state, so this logic can be unit tested without the
// user interface, and a login in progress survives screen rotation because
// Android keeps the ViewModel alive while the activity is recreated.
public class LoginViewModel extends ViewModel {

    // The account operations the ViewModel needs. UserRepository implements
    // this, and tests can supply a simple fake instead of a real database.
    public interface Accounts {
        UserRepository.AuthResult authenticate(String username, String password);

        UserRepository.CreateAccountResult createAccount(String username, String password);
    }

    public enum Status {
        IDLE,
        WORKING,
        MISSING_FIELDS,
        WEAK_PASSWORD,
        USERNAME_TAKEN,
        INVALID_CREDENTIALS,
        LOCKED,
        SUCCESS
    }

    // Everything the screen needs to display, in one immutable object
    public static final class State {
        public final Status status;
        public final boolean usernameMissing;
        public final boolean passwordMissing;
        public final PasswordPolicy.Result policyResult;

        private State(Status status, boolean usernameMissing, boolean passwordMissing,
                      PasswordPolicy.Result policyResult) {
            this.status = status;
            this.usernameMissing = usernameMissing;
            this.passwordMissing = passwordMissing;
            this.policyResult = policyResult;
        }

        static State of(Status status) {
            return new State(status, false, false, null);
        }
    }

    private final Accounts accounts;
    private final Executor executor;
    private final MutableLiveData<State> state = new MutableLiveData<>(State.of(Status.IDLE));

    LoginViewModel(Accounts accounts, Executor executor) {
        this.accounts = accounts;
        this.executor = executor;
    }

    public LiveData<State> getState() {
        return state;
    }

    // Checks the entered credentials against the users table
    public void logIn(String username, String password) {
        String user = clean(username);
        String pass = password == null ? "" : password;
        if (isWorking() || !hasRequiredFields(user, pass)) {
            return;
        }

        state.setValue(State.of(Status.WORKING));
        // Password hashing is intentionally slow, so it runs off the main thread
        executor.execute(() -> {
            UserRepository.AuthResult result = accounts.authenticate(user, pass);
            switch (result) {
                case SUCCESS:
                    state.postValue(State.of(Status.SUCCESS));
                    break;
                case LOCKED:
                    state.postValue(State.of(Status.LOCKED));
                    break;
                default:
                    // The same result for a wrong username or password,
                    // so the screen does not reveal which accounts exist
                    state.postValue(State.of(Status.INVALID_CREDENTIALS));
                    break;
            }
        });
    }

    // Creates an account if the password meets the policy and the username is free
    public void createAccount(String username, String password) {
        String user = clean(username);
        String pass = password == null ? "" : password;
        if (isWorking() || !hasRequiredFields(user, pass)) {
            return;
        }

        PasswordPolicy.Result policyResult = PasswordPolicy.check(user, pass);
        if (policyResult != PasswordPolicy.Result.ACCEPTABLE) {
            state.setValue(new State(Status.WEAK_PASSWORD, false, false, policyResult));
            return;
        }

        state.setValue(State.of(Status.WORKING));
        executor.execute(() -> {
            UserRepository.CreateAccountResult result = accounts.createAccount(user, pass);
            state.postValue(State.of(result == UserRepository.CreateAccountResult.SUCCESS
                    ? Status.SUCCESS : Status.USERNAME_TAKEN));
        });
    }

    // Called when the user edits a field, so old errors disappear
    public void clearMessages() {
        if (!isWorking()) {
            state.setValue(State.of(Status.IDLE));
        }
    }

    // Uses the shared InputValidator, so the login screen follows the same
    // rules as the rest of the app
    private boolean hasRequiredFields(String user, String pass) {
        boolean usernameMissing =
                InputValidator.checkRequired(user) != InputValidator.Result.VALID;
        boolean passwordMissing =
                InputValidator.checkRequired(pass) != InputValidator.Result.VALID;
        if (usernameMissing || passwordMissing) {
            state.setValue(new State(Status.MISSING_FIELDS, usernameMissing, passwordMissing, null));
            return false;
        }
        return true;
    }

    // Prevents double submissions while a check is running
    private boolean isWorking() {
        State current = state.getValue();
        return current != null && current.status == Status.WORKING;
    }

    // Usernames are trimmed; passwords are used exactly as typed
    private static String clean(String username) {
        return username == null ? "" : username.trim();
    }

    @Override
    protected void onCleared() {
        // The ViewModel is finished for good, not just rotating, so stop its thread
        if (executor instanceof ExecutorService) {
            ((ExecutorService) executor).shutdown();
        }
    }

    // Tells Android how to build a LoginViewModel with a real repository
    // and its own background thread
    public static ViewModelProvider.Factory factory(Context context) {
        UserRepository repository = new UserRepository(context.getApplicationContext());
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new LoginViewModel(repository, Executors.newSingleThreadExecutor());
            }
        };
    }
}