package com.degaltseva.transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа Transaction Service.
 * <p>
 * Отвечает за обработку финансовых операций:
 * переводы между счетами, пополнения, снятия средств.
 */
@SpringBootApplication
public class TransactionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionServiceApplication.class, args);
    }
}
