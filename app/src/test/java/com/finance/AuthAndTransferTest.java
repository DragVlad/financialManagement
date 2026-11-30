package com.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.dao.UserDao;
import com.finance.dao.WalletDao;
import com.finance.model.Category;
import com.finance.model.Income;
import com.finance.model.User;
import com.finance.model.Wallet;
import com.finance.service.AuthService;
import com.finance.service.TransferService;
import com.finance.service.ValidationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthAndTransferTest {

  private AuthService authService;
  private TransferService transferService;
  private ValidationService validationService;
  private Map<String, User> users;
  private Map<String, Wallet> wallets;

  @BeforeEach
  void setUp() {
    users = new HashMap<>();
    wallets = new HashMap<>();

    UserDao userDao =
        new UserDao() {
          @Override
          public User findByLogin(String login) {
            return users.get(login);
          }

          @Override
          public void save(User user) {
            users.put(user.getLogin(), user);
          }

          @Override
          public List<User> findAll() {
            return null;
          }
        };

    WalletDao walletDao =
        new WalletDao() {
          @Override
          public Wallet findByLogin(String login) {
            return wallets.get(login);
          }

          @Override
          public void save(Wallet wallet) {
            wallets.put(wallet.getLogin(), wallet);
          }

          @Override
          public void delete(String login) {
            wallets.remove(login);
          }
        };

    validationService = new ValidationService();
    authService = new AuthService(userDao, walletDao, validationService);
    transferService = new TransferService(userDao, walletDao, validationService);
  }

  @Test
  void testRegisterAndLogin() {
    authService.register("alice", "123");
    assertTrue(authService.login("alice", "123"));
    assertEquals("alice", authService.getCurrentUser().getLogin());
  }

  @Test
  void testLoginWrongPassword() {
    authService.register("alice", "123");
    assertThrows(IllegalArgumentException.class, () -> authService.login("alice", "wrong"));
  }

  @Test
  void testPasswordHashing() {
    String hash = AuthService.hash("secret");
    assertEquals(64, hash.length()); // SHA-256 всегда 64 символа в hex
    assertNotEquals("secret", hash);
  }

  @Test
  void testTransferBetweenUsers() {
    authService.register("alice", "123");
    authService.register("bob", "456");

    Wallet aliceWallet = wallets.get("alice");
    Wallet bobWallet = wallets.get("bob");

    aliceWallet.addCategory(new Category("Зарплата"));
    aliceWallet.addOperation(
        new Income(aliceWallet.findCategory("Зарплата"), new BigDecimal("1000"), LocalDate.now()));

    transferService.transfer(aliceWallet, "bob", "500", "Зарплата", LocalDate.now());

    assertEquals(new BigDecimal("500.00"), aliceWallet.getBalance());
    assertEquals(new BigDecimal("500.00"), bobWallet.getBalance());
  }

  @Test
  void testTransferInsufficientFunds() {
    authService.register("alice", "123");
    authService.register("bob", "456");
    Wallet aliceWallet = wallets.get("alice");
    aliceWallet.addCategory(new Category("Зарплата"));

    assertThrows(
        IllegalArgumentException.class,
        () -> transferService.transfer(aliceWallet, "bob", "500", "Зарплата", LocalDate.now()));
  }
}
