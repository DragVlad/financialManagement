package com.finance;

import com.finance.dao.UserDao;
import com.finance.dao.WalletDao;
import com.finance.model.User;
import com.finance.model.Wallet;
import com.finance.service.AuthService;
import com.finance.service.TransferService;
import com.finance.service.ValidationService;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AuthAndTransferTest {

    private AuthService authService;
    private TransferService transferService;
    private ValidationService validationService;
    private Map<String, User> users;
    private Map<String, Wallet> wallets;

    @Before
    public void setUp() {
        users = new HashMap<>();
        wallets = new HashMap<>();

        UserDao userDao = new UserDao() {
            public User findByLogin(String login) { return users.get(login); }
            public void save(User user) { users.put(user.getLogin(), user); }
            public java.util.List<User> findAll() { return null; }
        };
        
        WalletDao walletDao = new WalletDao() {
            public Wallet findByLogin(String login) { return wallets.get(login); }
            public void save(Wallet wallet) { wallets.put(wallet.getLogin(), wallet); }
            public void delete(String login) { wallets.remove(login); }
        };

        validationService = new ValidationService();
        authService = new AuthService(userDao, walletDao, validationService);
        transferService = new TransferService(userDao, walletDao, validationService);
    }

    @Test
    public void testRegisterAndLogin() {
        authService.register("alice", "123");
        assertTrue(authService.login("alice", "123"));
        assertEquals("alice", authService.getCurrentUser().getLogin());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoginWrongPassword() {
        authService.register("alice", "123");
        authService.login("alice", "wrong");
    }

    @Test
    public void testPasswordHashing() {
        String hash = AuthService.hash("secret");
        assertEquals(64, hash.length()); // SHA-256 всегда 64 символа в hex
        assertNotEquals("secret", hash);
    }

    @Test
    public void testTransferBetweenUsers() {
        authService.register("alice", "123");
        authService.register("bob", "456");
        
        Wallet aliceWallet = wallets.get("alice");
        Wallet bobWallet = wallets.get("bob");
        
        aliceWallet.addCategory(new com.finance.model.Category("Зарплата"));
        aliceWallet.addOperation(new com.finance.model.Income(
                aliceWallet.findCategory("Зарплата"), new java.math.BigDecimal("1000"), LocalDate.now()));
        
        transferService.transfer(aliceWallet, "bob", "500", "Зарплата", LocalDate.now());
        
        assertEquals(new java.math.BigDecimal("500.00"), aliceWallet.getBalance());
        assertEquals(new java.math.BigDecimal("500.00"), bobWallet.getBalance());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTransferInsufficientFunds() {
        authService.register("alice", "123");
        authService.register("bob", "456");
        Wallet aliceWallet = wallets.get("alice");
        aliceWallet.addCategory(new com.finance.model.Category("Зарплата"));
        
        transferService.transfer(aliceWallet, "bob", "500", "Зарплата", LocalDate.now());
    }
}