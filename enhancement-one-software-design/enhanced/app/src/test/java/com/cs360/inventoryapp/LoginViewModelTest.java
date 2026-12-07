package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

// Unit tests for the login logic, run without a device or a real database
public class LoginViewModelTest {

    // Makes LiveData update immediately during tests
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    // A fake account store with one user: sabri / correct horse battery
    private static class FakeAccounts implements LoginViewModel.Accounts {
        int authenticateCalls = 0;
        boolean locked = false;

        @Override
        public UserRepository.AuthResult authenticate(String username, String password) {
            authenticateCalls++;
            if (locked) {
                return UserRepository.AuthResult.LOCKED;
            }
            return username.equals("sabri") && password.equals("correct horse battery")
                    ? UserRepository.AuthResult.SUCCESS
                    : UserRepository.AuthResult.INVALID_CREDENTIALS;
        }

        @Override
        public UserRepository.CreateAccountResult createAccount(String username, String password) {
            return username.equals("sabri")
                    ? UserRepository.CreateAccountResult.USERNAME_TAKEN
                    : UserRepository.CreateAccountResult.SUCCESS;
        }
    }

    private final FakeAccounts accounts = new FakeAccounts();

    // Runs background work immediately, so results can be checked right away
    private final LoginViewModel viewModel = new LoginViewModel(accounts, Runnable::run);

    private LoginViewModel.Status status() {
        return viewModel.getState().getValue().status;
    }

    @Test
    public void correctLoginSucceeds() {
        viewModel.logIn("  sabri  ", "correct horse battery");
        assertEquals(LoginViewModel.Status.SUCCESS, status());
    }

    @Test
    public void wrongPasswordIsRejected() {
        viewModel.logIn("sabri", "wrong password here");
        assertEquals(LoginViewModel.Status.INVALID_CREDENTIALS, status());
    }

    @Test
    public void lockedAccountIsReported() {
        accounts.locked = true;
        viewModel.logIn("sabri", "correct horse battery");
        assertEquals(LoginViewModel.Status.LOCKED, status());
    }

    @Test
    public void missingFieldsAreFlaggedWithoutCheckingTheDatabase() {
        viewModel.logIn("", "   ");
        LoginViewModel.State state = viewModel.getState().getValue();
        assertEquals(LoginViewModel.Status.MISSING_FIELDS, state.status);
        assertTrue(state.usernameMissing);
        assertTrue(state.passwordMissing);
        assertEquals(0, accounts.authenticateCalls);
    }

    @Test
    public void weakPasswordIsRejectedBeforeSaving() {
        viewModel.createAccount("newuser", "short");
        LoginViewModel.State state = viewModel.getState().getValue();
        assertEquals(LoginViewModel.Status.WEAK_PASSWORD, state.status);
        assertEquals(PasswordPolicy.Result.TOO_SHORT, state.policyResult);
    }

    @Test
    public void takenUsernameIsReported() {
        viewModel.createAccount("sabri", "a long new passphrase");
        assertEquals(LoginViewModel.Status.USERNAME_TAKEN, status());
    }

    @Test
    public void newAccountIsCreated() {
        viewModel.createAccount("newuser", "a long new passphrase");
        assertEquals(LoginViewModel.Status.SUCCESS, status());
    }

    @Test
    public void secondTapWhileWorkingIsIgnored() {
        // This executor holds the work instead of running it, so the
        // ViewModel stays in the WORKING state
        List<Runnable> queued = new ArrayList<>();
        LoginViewModel slowViewModel = new LoginViewModel(accounts, queued::add);

        slowViewModel.logIn("sabri", "correct horse battery");
        slowViewModel.logIn("sabri", "correct horse battery");

        assertEquals(1, queued.size());
        assertEquals(LoginViewModel.Status.WORKING, slowViewModel.getState().getValue().status);
    }
}