package com.finance;

import com.finance.cli.CommandParser;
import com.finance.cli.ConsoleApp;
import com.finance.cli.OutputFormatter;
import com.finance.dao.FileStorage;
import com.finance.dao.UserDaoImpl;
import com.finance.dao.WalletDaoImpl;
import com.finance.service.AuthService;
import com.finance.service.ReportService;
import com.finance.service.TransferService;
import com.finance.service.ValidationService;
import com.finance.service.WalletService;

public class Main {

    public static void main(String[] args) {
        FileStorage fileStorage = new FileStorage("data");
        fileStorage.ensureDirectories();

        UserDaoImpl userDao = new UserDaoImpl(fileStorage);
        WalletDaoImpl walletDao = new WalletDaoImpl(fileStorage);

        ValidationService validationService = new ValidationService();
        AuthService authService = new AuthService(userDao, walletDao, validationService);
        WalletService walletService = new WalletService(validationService);
        TransferService transferService = new TransferService(userDao, walletDao, validationService);
        ReportService reportService = new ReportService(fileStorage);

        OutputFormatter formatter = new OutputFormatter();
        CommandParser parser = new CommandParser();

        ConsoleApp app = new ConsoleApp(
                authService,
                walletService,
                transferService,
                reportService,
                userDao,
                walletDao,
                formatter,
                parser,
                System.in,
                System.out
        );

        app.start();
    }
}