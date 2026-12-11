package com.example.banking.service;

import com.example.banking.dto.AccountResponse;
import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.UpdateAccountRequest;
import com.example.banking.entity.Account;
import com.example.banking.exception.DuplicateResourceException;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        String resolvedNumber = resolveAccountNumber(request.accountNumber());

        Account account = new Account();
        account.setAccountNumber(resolvedNumber);
        account.setAccountHolderName(request.accountHolderName().trim());
        account.setBalance(request.balance() != null ? request.balance() : BigDecimal.ZERO);
        if (request.currency() != null && !request.currency().isBlank()) {
            account.setCurrency(request.currency().trim().toUpperCase());
        }

        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        return AccountResponse.from(findAccountOrThrow(id));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse updateAccount(Long id, UpdateAccountRequest request) {
        Account account = findAccountOrThrow(id);

        if (request.accountHolderName() != null && !request.accountHolderName().isBlank()) {
            account.setAccountHolderName(request.accountHolderName().trim());
        }
        if (request.balance() != null) {
            account.setBalance(request.balance());
        }
        if (request.status() != null) {
            account.setStatus(request.status());
        }

        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = findAccountOrThrow(id);
        accountRepository.delete(account);
    }

    private Account findAccountOrThrow(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }

    private String resolveAccountNumber(String requestedNumber) {
        if (requestedNumber != null && !requestedNumber.isBlank()) {
            String trimmed = requestedNumber.trim();
            if (accountRepository.existsByAccountNumber(trimmed)) {
                throw new DuplicateResourceException("Account number already exists: " + trimmed);
            }
            return trimmed;
        }

        String candidate;
        do {
            long digits = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
            candidate = String.valueOf(digits);
        } while (accountRepository.existsByAccountNumber(candidate));
        return candidate;
    }
}
